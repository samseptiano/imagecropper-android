package com.samseptiano.imagecropper.internal

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.scale
import com.samseptiano.imagecropper.CropShape
import com.samseptiano.imagecropper.GridLinesVisibility
import com.samseptiano.imagecropper.util.Extensions.coerceInOrderAgnostic
import com.samseptiano.imagecropper.util.Extensions.isInsideRect
import com.samseptiano.imagecropper.util.GestureUtils
import com.samseptiano.imagecropper.util.MathUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

internal class CropStateManager(
    bitmap: Bitmap,
    private val cropShape: CropShape,
    private val contentScale: ContentScale,
    private val gridLinesVisibility: GridLinesVisibility,
    private val handleRadius: Dp,
    private val touchPadding: Dp
) {

    private val _state = MutableStateFlow(CropState(bitmap))
    val state = _state.asStateFlow()
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    private var dragMode: DragMode = DragMode.None
    private val density get() = Resources.getSystem().displayMetrics.density
    private val handleRadiusPx: Float get() = handleRadius.value * density

    /**
     * Full-resolution bitmap. All rotate/flip operations are applied to this,
     * and the display bitmap in [CropState] is always derived by scaling it.
     * This prevents progressive quality loss on every transform.
     */
    private var fullBitmap: Bitmap = bitmap

    init {
        reset(bitmap)
    }

    fun updateCanvasSize(canvasSize: Size) {
        // Always re-scale from the full-resolution source
        setState(canvasSize, fullBitmap)
    }

    fun crop(): Bitmap {
        val state = state.value
        val imageRect = state.imageRect
        val cropRect = state.cropRect

        // Map crop rect from display coordinates back to full-resolution coordinates
        val scaleX = fullBitmap.width / imageRect.width
        val scaleY = fullBitmap.height / imageRect.height

        val cropX = ((cropRect.left - imageRect.left) * scaleX).toInt()
        val cropY = ((cropRect.top - imageRect.top) * scaleY).toInt()
        val cropWidth = (cropRect.width * scaleX).toInt()
        val cropHeight = (cropRect.height * scaleY).toInt()

        val x = cropX.coerceIn(0, fullBitmap.width)
        val y = cropY.coerceIn(0, fullBitmap.height)
        val width = cropWidth.coerceIn(0, fullBitmap.width - x)
        val height = cropHeight.coerceIn(0, fullBitmap.height - y)

        return Bitmap.createBitmap(
            fullBitmap,
            x, y,
            width, height
        )
    }

    fun onDragStart(offset: Offset) {

        val activeHandle = findActiveHandle(offset)

        dragMode = when {
            activeHandle != null -> DragMode.Handle(activeHandle)
            offset.isInsideRect(state.value.cropRect) -> DragMode.Move
            else -> DragMode.None
        }

        _state.update { cropState ->
            cropState.copy(
                isDragging = dragMode != DragMode.None,
                gridlinesActive = if (gridLinesVisibility == GridLinesVisibility.ON_TOUCH) {
                    dragMode != DragMode.None
                } else {
                    cropState.gridlinesActive
                }
            )
        }

    }

    fun onDragEnd() {
        _state.update { cropState ->
            cropState.copy(
                isDragging = false,
                gridlinesActive = if (gridLinesVisibility != GridLinesVisibility.ALWAYS) {
                    false
                } else cropState.gridlinesActive
            )
        }
        dragMode = DragMode.None
    }

    fun onDrag(dragAmount: Offset) {
        when (val dragMode = dragMode) {
            is DragMode.Handle -> dragHandles(dragMode.handle, dragAmount)

            DragMode.Move -> moveCropRect(dragAmount)

            DragMode.None -> {}
        }
    }

    fun rotateClockwise() = transformBitmap { matrix -> matrix.postRotate(90f) }

    fun rotateAntiClockwise() = transformBitmap { matrix -> matrix.postRotate(-90f) }

    fun flipHorizontally() = transformBitmap { matrix ->
        // Scale then translate so the flipped image stays in positive bounds
        matrix.postScale(-1f, 1f)
        matrix.postTranslate(fullBitmap.width.toFloat(), 0f)
    }

    fun flipVertically() = transformBitmap { matrix ->
        matrix.postScale(1f, -1f)
        matrix.postTranslate(0f, fullBitmap.height.toFloat())
    }

    private fun transformBitmap(transformation: (Matrix) -> Unit) {
        val matrix = Matrix().apply(transformation)
        val newFullBitmap = Bitmap.createBitmap(
            fullBitmap, 0, 0,
            fullBitmap.width, fullBitmap.height,
            matrix, true
        )
        // Replace the full-res source; display version will be re-derived in setState
        fullBitmap = newFullBitmap
        reset(newFullBitmap)
    }

    private fun moveCropRect(dragAmount: Offset) {

        val currentRect = state.value.cropRect
        val imageRect = state.value.imageRect

        val newLeft = (currentRect.left + dragAmount.x).coerceInOrderAgnostic(
            imageRect.left,
            imageRect.right - currentRect.width
        )
        val newTop = (currentRect.top + dragAmount.y).coerceInOrderAgnostic(
            imageRect.top,
            imageRect.bottom - currentRect.height
        )

        val newRect = Rect(
            left = newLeft,
            top = newTop,
            right = newLeft + currentRect.width,
            bottom = newTop + currentRect.height
        )

        _state.update {
            it.copy(
                cropRect = newRect,
                handles = GestureUtils.getNewHandleMeasures(newRect, handleRadiusPx)
            )
        }

    }

    private fun dragHandles(activeHandle: DragHandle, dragAmount: Offset) {
        val adjustedDragAmount = if (cropShape is CropShape.FreeForm) {
            dragAmount
        } else {
            getDragAmountForShape(dragAmount, activeHandle)
        }

        GestureUtils.getNewRectMeasures(
            activeHandle = activeHandle,
            dragAmount = adjustedDragAmount,
            imageRect = state.value.imageRect,
            cropRect = state.value.cropRect,
            minCropSize = MIN_CROP_SIZE
        )?.let { newRect ->
            _state.update {
                it.copy(
                    cropRect = newRect,
                    handles = GestureUtils.getNewHandleMeasures(
                        newRect,
                        handleRadiusPx
                    )
                )
            }
        }
    }

    private fun getDragAmountForShape(dragAmount: Offset, handle: DragHandle): Offset {

        val aspectRatio = state.value.aspectRatio
        val dx = dragAmount.x
        val dy = dragAmount.y
        val xConstraint = abs(dragAmount.x)
        val xConstraintDeltaY = xConstraint / aspectRatio
        val yConstraint = abs(dragAmount.y)
        val yConstraintDeltaX = yConstraint * aspectRatio

        return when (handle) {
            DragHandle.TopLeft -> {
                val sign = if (dx < 0 && dy < 0) -1 else 1 // prioritize cropping in
                val xConstraintCropIn = minOf(xConstraint, xConstraintDeltaY)
                val yConstraintCropIn = minOf(yConstraint, yConstraintDeltaX)
                return if (xConstraintCropIn <= yConstraintCropIn) {
                    Offset(sign * xConstraint, sign * xConstraintDeltaY)
                } else {
                    Offset(sign * yConstraintDeltaX, sign * yConstraint)
                }
            }

            DragHandle.TopRight -> {
                val sign = if (dx > 0 && dy < 0) -1 else 1 // prioritize cropping in
                val xConstraintCropIn = minOf(xConstraint, xConstraintDeltaY)
                val yConstraintCropIn = minOf(yConstraint, yConstraintDeltaX)
                return if (xConstraintCropIn <= yConstraintCropIn) {
                    Offset(-sign * xConstraint, sign * xConstraintDeltaY)
                } else {
                    Offset(-sign * yConstraintDeltaX, sign * yConstraint)
                }

            }

            DragHandle.BottomLeft -> {
                val sign = if (dx < 0 && dy > 0) -1 else 1 // prioritize cropping in
                val xConstraintCropIn = minOf(xConstraint, xConstraintDeltaY)
                val yConstraintCropIn = minOf(yConstraint, yConstraintDeltaX)
                return if (xConstraintCropIn <= yConstraintCropIn) {
                    Offset(sign * xConstraint, -sign * xConstraintDeltaY)
                } else {
                    Offset(sign * yConstraintDeltaX, -sign * yConstraint)
                }
            }

            DragHandle.BottomRight -> {
                val sign = if (dx > 0 && dy > 0) -1 else 1 // prioritize cropping in
                val xConstraintCropIn = minOf(xConstraint, xConstraintDeltaY)
                val yConstraintCropIn = minOf(yConstraint, yConstraintDeltaX)
                return if (xConstraintCropIn <= yConstraintCropIn) {
                    Offset(-sign * xConstraint, -sign * xConstraintDeltaY)
                } else {
                    Offset(-sign * yConstraintDeltaX, -sign * yConstraint)
                }
            }

            else -> Offset.Zero
        }

    }

    private fun findActiveHandle(offset: Offset): DragHandle? {
        // TODO: Allow cropping with all handles in locked aspect ratios
        val handles = if (cropShape is CropShape.FreeForm) {
            state.value.handles.getAllNamedHandles()
        } else {
            state.value.handles.getCornerNamedHandles()
        }

        handles.forEach { (handle, handleType) ->
            val padding = touchPadding.value * density
            val paddedHandle = Rect(
                Offset(handle.left - padding, handle.top - padding),
                Size(handle.width + padding * 2, handle.height + padding * 2)
            )
            if (offset.isInsideRect(paddedHandle)) {
                return handleType
            }
        }

        return null

    }

    private fun reset(bitmap: Bitmap) {
        coroutineScope.launch {
            setState(
                state.value.canvasSize,
                bitmap
            )
        }
    }

    private fun setState(
        canvasSize: Size,
        bitmap: Bitmap
    ) {

        if (canvasSize == Size.Zero) {
            return
        }

        val imageWidth = bitmap.width.toFloat()
        val imageHeight = bitmap.height.toFloat()

        val scaledSize = MathUtils.calculateScaledSize(
            srcWidth = imageWidth,
            srcHeight = imageHeight,
            dstWidth = canvasSize.width,
            dstHeight = canvasSize.height,
            contentScale = contentScale
        )

        // Display bitmap is a scaled copy used only for rendering
        val displayBitmap = bitmap.scale(scaledSize.width.toInt(), scaledSize.height.toInt())

        val offsetX = (canvasSize.width - scaledSize.width) / 2f
        val offsetY = (canvasSize.height - scaledSize.height) / 2f

        val aspectRatio = when (cropShape) {
            is CropShape.FreeForm -> null
            is CropShape.AspectRatio -> cropShape.ratio
            is CropShape.Original -> imageWidth / imageHeight
        }

        val cropSize: Size
        val cropOffset: Offset

        if (aspectRatio != null) {
            val availableWidth = scaledSize.width
            val availableHeight = scaledSize.height

            var cropWidth = availableWidth
            var cropHeight = cropWidth / aspectRatio

            if (cropHeight > availableHeight) {
                cropHeight = availableHeight
                cropWidth = cropHeight * aspectRatio
            }

            cropSize = Size(cropWidth, cropHeight)
            cropOffset = Offset(
                offsetX + (availableWidth - cropWidth) / 2,
                offsetY + (availableHeight - cropHeight) / 2
            )
        } else {
            // Free form
            cropSize = Size(scaledSize.width, scaledSize.height)
            cropOffset = Offset(offsetX, offsetY)
        }
        val cropRect = Rect(cropOffset, cropSize)

        _state.update {
            it.copy(
                canvasSize = canvasSize,
                bitmap = displayBitmap,
                imageRect = Rect(
                    Offset(offsetX, offsetY),
                    Size(scaledSize.width, scaledSize.height)
                ),
                imageBitmap = displayBitmap.asImageBitmap(),
                cropRect = cropRect,
                handles = GestureUtils.getNewHandleMeasures(cropRect, handleRadiusPx),
                gridlinesActive = gridLinesVisibility == GridLinesVisibility.ALWAYS,
                aspectRatio = when (cropShape) {
                    is CropShape.AspectRatio -> cropShape.ratio
                    CropShape.FreeForm -> 0f
                    CropShape.Original -> imageWidth / imageHeight
                }
            )
        }

    }

    companion object {
        private const val MIN_CROP_SIZE = 250f
    }

}