package com.example.ggboy.ai;

/** User-selectable rendering modes. Pixel-art scaling is deliberately kept separate
 * from neural illustration upscaling so pixel geometry is not accidentally softened. */
public enum EnhancementMode {
    ORIGINAL,
    PIXEL_PRESERVE,
    ILLUSTRATION_AI
}
