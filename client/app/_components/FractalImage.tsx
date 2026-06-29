import React from "react";

interface FractalImageProps {
  imageData: string;
  isDragging: boolean;
  dragOffset: { x: number; y: number };
  isInteracting: boolean;
}

export function FractalImage({
  imageData,
  isDragging,
  dragOffset,
  isInteracting,
}: FractalImageProps) {
  if (!imageData) {
    return <div className="text-white">Loading...</div>;
  }

  return (
    <div
      style={{
        transform:
          isInteracting && isDragging
            ? `translate(${dragOffset.x}px, ${dragOffset.y}px)`
            : "none",
        transition: isDragging ? "none" : "transform 0.2s ease-out",
      }}
    >
      <img
        src={imageData}
        draggable="false"
        onDragStart={(e) => e.preventDefault()}
        alt="Fractal"
        className="max-w-none max-h-none"
        style={{ cursor: isDragging ? "grabbing" : "grab" }}
      />
    </div>
  );
}
