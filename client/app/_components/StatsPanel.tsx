import React from "react";
import { motion } from "framer-motion";

interface StatsPanelProps {
  show: boolean;
  stats: any;
  panX: number;
  panY: number;
}

export function StatsPanel({ show, stats, panX, panY }: StatsPanelProps) {
  if (!show) return null;

  return (
    <motion.div
      className="absolute bottom-4 left-4 p-4 bg-black bg-opacity-80 rounded-lg text-white max-w-md shadow-lg border border-gray-700"
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <h2 className="text-lg font-bold mb-3">Statistics</h2>
      <div className="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
        <div className="flex justify-between">
          <span>Generation Time:</span>
          <span className="font-mono">{stats.totalGenerationTime || 0} ms</span>
        </div>
        <div className="flex justify-between">
          <span>Average Generation Time:</span>
          <span className="font-mono">
            {stats.averageGenerationTime || 0} ms
          </span>
        </div>
        <div className="flex justify-between">
          <span>Average time per task:</span>
          <span className="font-mono">{stats.averageTaskTime || 0} ms</span>
        </div>
        <div className="flex justify-between">
          <span>Total Iterations:</span>
          <span className="font-mono">{stats.totalIterations || 0}</span>
        </div>
        <div className="flex justify-between">
          <span>Number of Generations:</span>
          <span className="font-mono">{stats.generationCount || 0}</span>
        </div>
        <div className="flex justify-between">
          <span>Position (X, Y):</span>
          <span className="font-mono">
            {panX.toFixed(4)}, {panY.toFixed(4)}
          </span>
        </div>
      </div>

      <div className="mt-3 pt-3 border-t border-gray-700">
        <h3 className="text-sm font-bold mb-2">Executions per mode</h3>
        <div className="grid grid-cols-3 gap-2 text-xs">
          <div className="flex flex-col items-center p-1 bg-gray-800 rounded">
            <div className="font-bold">Pixel</div>
            <div>{stats.pixelExecutions || 0}</div>
          </div>
          <div className="flex flex-col items-center p-1 bg-gray-800 rounded">
            <div className="font-bold">Row</div>
            <div>{stats.rowExecutions || 0}</div>
          </div>
          <div className="flex flex-col items-center p-1 bg-gray-800 rounded">
            <div className="font-bold">Grid</div>
            <div>{stats.gridExecutions || 0}</div>
          </div>
          <div className="flex flex-col items-center p-1 bg-gray-800 rounded">
            <div className="font-bold">Column</div>
            <div>{stats.columnExecutions || 0}</div>
          </div>
        </div>
      </div>
    </motion.div>
  );
}
