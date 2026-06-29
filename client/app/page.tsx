"use client";

import React, { useEffect, useRef, useState } from "react";
import { StatsPanel } from "./_components/StatsPanel";
import { ControlsPanel } from "./_components/ControlsPanel";
import { NavigationControls } from "./_components/NavigationControls";
import { FractalImage } from "./_components/FractalImage";
import { InfoBar } from "./_components/InfoBar";
import { useFractalImage } from "./_hooks/useFractalImage";
import { useZoomPan } from "./_hooks/useZoomPan";
import { useHistory } from "./_hooks/useHistory";
import { useInteractionState } from "./_hooks/useInteractionState";
import { DownloadButton } from "./_components/DownloadButton";

export default function Home() {
  const [fractalType, setFractalType] = useState("auto");
  const [showStats, setShowStats] = useState(true);
  const [size, setSize] = useState(1000);

  const [isJulia, setIsJulia] = useState(false);
  const [juliaRe, setJuliaRe] = useState(0.355);
  const [juliaIm, setJuliaIm] = useState(0.355);

  const imageContainerRef = useRef<HTMLDivElement>(null);

  // Setup custom hooks
  const { isInteracting, startInteraction, endInteraction } =
    useInteractionState();

  const {
    zoom,
    panX,
    panY,
    mousePosition,
    dragOffset,
    isDraggingRef,
    resetView,
    zoomAtPoint,
    handleWheel,
    handleMouseDown,
    handleMouseMove,
    handleMouseUp,
    moveInDirection,
    getState,
    setState,
  } = useZoomPan({
    onInteractionStart: startInteraction,
    onInteractionEnd: endInteraction,
  });

  const { imageData, loading, stats, getImage, getPreviewImage, iterations, getProgressiveImage,  preloadAdjacentAreas, downloadImage } =
    useFractalImage({ size });

  const { saveState, goBack, goForward, canGoBack, canGoForward } =
    useHistory();

  // Combined useEffect for all image-related operations
  useEffect(() => {
    console.log("Image effect triggered");
    
    // 1. Save state for history
    saveState({ zoom, panX, panY });
    
    // 2. Track current requests to avoid race conditions
    const requestId = Date.now();
    let active = true;
    
    // 3. Handle image generation based on interaction state
    if (isInteracting) {
      // Low quality preview during interaction
      getPreviewImage(zoom, panX, panY, fractalType, isJulia, juliaRe, juliaIm);
    } else {
      // First show fast preview, then upgrade quality
      getPreviewImage(zoom, panX, panY, fractalType, isJulia, juliaRe, juliaIm)
        .then(() => {
          if (!active) return;
          
          // Progressively upgrade quality (note: isn't affecting loading state)
          getProgressiveImage(zoom, panX, panY, fractalType, isJulia, juliaRe, juliaIm, true);
        });
        
      // Use an immediate timeout to avoid the loading check causing an infinite loop
      setTimeout(() => {
        if (active) {
          // Preload adjacent areas separately, not dependent on loading state
          preloadAdjacentAreas(zoom, panX, panY);
        }
      }, 100);
    }
    
    return () => {
      active = false;
    };
  }, [zoom, panX, panY, fractalType, isInteracting, isJulia, juliaRe, juliaIm]); // Remove functions & loading
  
  // Keep keyboard navigation as a separate useEffect since it's unrelated
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      switch (e.key) {
        case "r":
          resetView();
          break;
        case "+":
          zoomAtPoint(1.2, mousePosition.x, mousePosition.y);
          break;
        case "-":
          zoomAtPoint(0.8, mousePosition.x, mousePosition.y);
          break;
        case "s":
          setShowStats((prev) => !prev);
          break;
        case "ArrowUp":
          moveInDirection("up");
          break;
        case "ArrowDown":
          moveInDirection("down");
          break;
        case "ArrowLeft":
          moveInDirection("left");
          break;
        case "ArrowRight":
          moveInDirection("right");
          break;
        case "b":
          const prevState = goBack();
          if (prevState) setState(prevState);
          break;
        case "n":
          const nextState = goForward();
          if (nextState) setState(nextState);
          break;
      }
    };

    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [
    mousePosition,
    resetView,
    zoomAtPoint,
    moveInDirection,
    goBack,
    goForward,
    setState,
  ]);

  const handleImageContainerWheel = (e: React.WheelEvent<HTMLDivElement>) => {
    handleWheel(e, imageContainerRef);
  };

  const handleImageContainerMouseMove = (
    e: React.MouseEvent<HTMLDivElement>
  ) => {
    handleMouseMove(e, imageContainerRef, size);
  };

  const handleGoBack = () => {
    const prevState = goBack();
    if (prevState) setState(prevState);
  };

  const handleGoForward = () => {
    const nextState = goForward();
    if (nextState) setState(nextState);
  };

  return (
    <main className="relative w-screen h-screen overflow-hidden bg-black">
      <div
        ref={imageContainerRef}
        className="w-full h-full flex items-center justify-center"
        onWheel={handleImageContainerWheel}
        onMouseDown={handleMouseDown}
        onMouseMove={handleImageContainerMouseMove}
        onMouseUp={handleMouseUp}
        onMouseLeave={handleMouseUp}
      >
        <FractalImage
          imageData={imageData}
          isDragging={isDraggingRef.current}
          dragOffset={dragOffset}
          isInteracting={isInteracting}
        />

        {loading && (
          <div className="fixed bottom-6 right-6 flex items-center bg-black/80 text-white p-3 rounded-lg border border-purple-500 shadow-lg">
            <div className="animate-spin h-6 w-6 mr-3 rounded-full border-2 border-t-transparent border-purple-500"></div>
            <div className="text-xs">
              <div>Zoom: {zoom.toFixed(2)}x</div>
              <div>X: {panX.toFixed(4)}</div>
              <div>Y: {panY.toFixed(4)}</div>
            </div>
          </div>
        )}
      </div>

      <ControlsPanel
        fractalType={fractalType}
        setFractalType={setFractalType}
        zoom={zoom}
        size={size}
        setSize={setSize}
        mousePosition={mousePosition}
        zoomAtPoint={zoomAtPoint}
        showStats={showStats}
        setShowStats={setShowStats}
        isJulia={isJulia}
        setIsJulia={setIsJulia}
        juliaRe={juliaRe}
        setJuliaRe={setJuliaRe}
        juliaIm={juliaIm}
        setJuliaIm={setJuliaIm}
        iterations={iterations.current}
      />
      
      {/* Add download button near navigation controls */}
      <div className="fixed left-50 top-6 transform -translate-x-1/2 flex flex-row gap-4">
        <NavigationControls
          canGoBack={canGoBack}
          canGoForward={canGoForward}
          onGoBack={handleGoBack}
          onGoForward={handleGoForward}
        />
        <DownloadButton 
          onDownload={downloadImage} 
          disabled={!imageData || loading}
        />
      </div>

      <StatsPanel show={showStats} stats={stats} panX={panX} panY={panY} />

      <InfoBar
        zoom={zoom}
        size={size}
        panX={panX}
        panY={panY}
        isInteracting={isInteracting}
      />
    </main>
  );
}
