import { useCallback, useState, useRef, useEffect } from "react";

interface UseFractalImageProps {
  size: number;
}

export function useFractalImage({ size }: UseFractalImageProps) {
  const [imageData, setImageData] = useState("");
  const [loading, setLoading] = useState(false);
  const [stats, setStats] = useState<any>({});

  const iterationsParam = useRef(0);

  const calculateIterations = useCallback((currentZoom: number, isJulia = false) => {
    const baseIterations = 250; // Adjusted base value
    let calculatedIterations = Math.floor(
      baseIterations * Math.pow(currentZoom, 0.5) // Significantly reduced exponent
    );
    
    // Divide iterations by 10 for Julia sets
    if (isJulia) {
      calculatedIterations = Math.floor(calculatedIterations / 10);
    }
    
    iterationsParam.current = calculatedIterations;
    return Math.min(1500, Math.max(100, calculatedIterations)); // Keep range: 100-1500
  }, []);

  const calculatePreviewIterations = useCallback((currentZoom: number, isJulia = false) => {
    const baseIterations = 80; // Slightly reduced base value
    let calculatedIterations = Math.floor(
      baseIterations * Math.pow(currentZoom, 0.3) // Significantly reduced exponent
    );
    
    // Divide iterations by 10 for Julia sets
    if (isJulia) {
      calculatedIterations = Math.floor(calculatedIterations / 10);
    }
    
    iterationsParam.current = calculatedIterations;
    return Math.min(300, Math.max(50, calculatedIterations)); // Keep range: 50-300
  }, []);

  const getStats = useCallback(async () => {
    try {
      const response = await fetch("http://127.0.0.1:8080/stats");
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }

      const contentType = response.headers.get("content-type");
      if (contentType && contentType.includes("application/json")) {
        const data = await response.json();
        setStats(data);
      } else {
        const text = await response.text();
        try {
          setStats(JSON.parse(text));
        } catch (e) {
          console.error("Error parsing stats:", e, "Raw text:", text);
          setStats({});
        }
      }
    } catch (error) {
      console.error("Error fetching stats:", error);
    }
  }, []);

  // Modify the getPreviewImage function to return a Promise
  const getPreviewImage = useCallback(
    async (zoom: number, panX: number, panY: number, fractalType: string, isJulia: boolean, juliaRe: number, juliaIm: number) => {
      setLoading(true);
      try {
        const iterations = calculatePreviewIterations(zoom, isJulia);
        const response = await fetch(
          `http://127.0.0.1:8080/mandelbrot/pixel/${zoom}/${panX}/${panY}/${iterations}?size=${size}&isJulia=${isJulia}&juliaRe=${juliaRe}&juliaIm=${juliaIm}`,
          {
            headers: {
              Accept: "application/json",
            },
          }
        );

        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }

        const data = await response.json();
        setImageData(data.imageData);
        return data; // Return the data for promise chaining
      } catch (error) {
        console.error("Error fetching preview image:", error);
      } finally {
        setLoading(false);
      }
    },
    [calculatePreviewIterations, size]
  );

  const getImage = useCallback(
    async (zoom: number, panX: number, panY: number, fractalType: string, isJulia: boolean, juliaRe: number, juliaIm: number) => {
      setLoading(true);
      try {
        const iterations = calculateIterations(zoom, isJulia);
        console.log(
          `Fetching image with iterations: ${iterations}, size: ${size}`
        );

        let effectiveFractalType = fractalType;


        if (fractalType === "auto") {
          if (iterations < 500) {
            effectiveFractalType = "pixel";
          } else if (iterations <= 3000) {
            effectiveFractalType = "row";
          } else {
            effectiveFractalType = "grid";
          }
          console.log(
            `Auto-selected fractal type: ${effectiveFractalType} based on ${iterations} iterations`
          );
        }

        const response = await fetch(
          `http://127.0.0.1:8080/mandelbrot/${effectiveFractalType}/${zoom}/${panX}/${panY}/${iterations}?size=${size}&isJulia=${isJulia}&juliaRe=${juliaRe}&juliaIm=${juliaIm}`,
          {
            headers: {
              Accept: "application/json",
            },
          }
        );

        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }

        const data = await response.json();
        setImageData(data.imageData);
        await getStats();
      } catch (error) {
        console.error("Error fetching image:", error);
      } finally {
        setLoading(false);
      }
    },
    [calculateIterations, getStats, size]
  );

  // Add a preserveLoading parameter to getProgressiveImage
  const getProgressiveImage = useCallback(
    async (zoom: number, panX: number, panY: number, fractalType: string, isJulia: boolean, juliaRe: number, juliaIm: number, preserveLoading = false) => {
      if (!preserveLoading) setLoading(true);
      const timestamp = Date.now();
    
      try {
        // Already have a preview image at this point, just silently upgrade quality
        
        // Step 2: Medium quality (without clearing previous image)
        const mediumQualitySize = Math.min(size, Math.floor(size / 1.5));
        const mediumQualityIterations = Math.floor(calculateIterations(zoom, isJulia) / 2);
        
        await fetch(
          `http://127.0.0.1:8080/mandelbrot/pixel/${zoom}/${panX}/${panY}/${mediumQualityIterations}?` +
          `size=${mediumQualitySize}&isJulia=${isJulia}&juliaRe=${juliaRe}&juliaIm=${juliaIm}&t=${timestamp}`
        )
        .then(response => response.json())
        .then(data => setImageData(data.imageData))
        .catch(() => {});
        
        // Step 3: Full quality with optimal generator
        await getImage(zoom, panX, panY, fractalType, isJulia, juliaRe, juliaIm);
        
      } catch (error) {
        console.error("Error in progressive rendering:", error);
      } finally {
        setLoading(false);
      }
    }, [size, calculateIterations, getImage]);

  interface PreloadOffset {
    x: number;
    y: number;
  }

  const preloadAdjacentAreas = useCallback((zoom: number, panX: number, panY: number): void => {
    const preloadOffsets: PreloadOffset[] = [
      { x: 0.2, y: 0 }, { x: -0.2, y: 0 },
      { x: 0, y: 0.2 }, { x: 0, y: -0.2 }
    ];

    // Low-priority background fetches - don't affect loading state
    preloadOffsets.forEach(offset => {
      fetch(`http://127.0.0.1:8080/mandelbrot/pixel/${zoom}/${panX + offset.x}/${panY + offset.y}/100?size=${size / 2}&preload=true&t=${Date.now()}`)
        .catch(() => {}); 
    });
  }, [size]); // Remove loading from dependencies

  // Add download function
  const downloadImage = useCallback(() => {
    if (!imageData) return;
    
    // Extract base64 data - ensure it's properly formatted
    const dataUrl = imageData.startsWith('data:') 
      ? imageData 
      : `data:image/png;base64,${imageData}`;
    
    // Create an anchor element for download
    const link = document.createElement('a');
    link.href = dataUrl;
    link.download = `fractal-${new Date().toISOString().slice(0, 19).replace(/:/g, '-')}.png`;
    
    // Trigger download
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  }, [imageData]);

  return {
    imageData,
    loading,
    stats,
    getImage,
    getPreviewImage,
    iterations: iterationsParam,
    getProgressiveImage,
    preloadAdjacentAreas,
    downloadImage, // Export the new function
  };
}
