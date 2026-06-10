package com.yourcompany.pdfscanner.utils

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc

object AutoCropper {

    fun crop(bitmap: Bitmap): Bitmap? {

        // =========================
        // 1. INPUT → MAT
        // =========================
        val original = Mat()
        Utils.bitmapToMat(bitmap, original)

        val gray = Mat()

        // =========================
        // 2. GRAYSCALE
        // =========================
        Imgproc.cvtColor(original, gray, Imgproc.COLOR_BGR2GRAY)

        // =========================
        // 3. BLUR (reduce noise)
        // =========================
        Imgproc.GaussianBlur(gray, gray, Size(5.0, 5.0), 0.0)

        // =========================
        // 4. EDGE DETECTION
        // =========================
        Imgproc.Canny(gray, gray, 50.0, 150.0)

        // =========================
        // 5. DILATE (connect broken edges)
        // =========================
        val kernel = Imgproc.getStructuringElement(
            Imgproc.MORPH_RECT,
            Size(5.0, 5.0)
        )
        Imgproc.dilate(gray, gray, kernel)

        // =========================
        // 6. FIND CONTOURS
        // =========================
        val contours = mutableListOf<MatOfPoint>()
        Imgproc.findContours(
            gray,
            contours,
            Mat(),
            Imgproc.RETR_LIST,
            Imgproc.CHAIN_APPROX_SIMPLE
        )

        if (contours.isEmpty()) return null

        var bestContour: MatOfPoint2f? = null
        var maxArea = 0.0

        // =========================
        // 7. FIND BIGGEST CONTOUR
        // =========================
        for (c in contours) {

            val area = Imgproc.contourArea(c)

            if (area < 3000)
                continue

            val curve = MatOfPoint2f(*c.toArray())

            val poly = MatOfPoint2f()

            Imgproc.approxPolyDP(
                curve,
                poly,
                0.02 * Imgproc.arcLength(curve, true),
                true
            )

            if (
                poly.total() == 4L &&
                area > maxArea
            ) {
                bestContour = poly
                maxArea = area
            }
        }

        if (bestContour == null) return null

        // =========================
        // 8. SORT POINTS
        // =========================
        val pts = sortPoints(bestContour)

        // =========================
        // 9. OUTPUT SIZE (A4 ratio)
        // =========================
        val points = pts.toArray()

        val tl = points[0]
        val tr = points[1]
        val br = points[2]
        val bl = points[3]

        val widthTop =
            distance(tl, tr)

        val widthBottom =
            distance(bl, br)

        val heightLeft =
            distance(tl, bl)

        val heightRight =
            distance(tr, br)

        var width =
            maxOf(widthTop, widthBottom)

        var height =
            maxOf(heightLeft, heightRight)


        val dst = MatOfPoint2f(
            Point(0.0, 0.0),
            Point(width, 0.0),
            Point(width, height),
            Point(0.0, height)
        )

        // =========================
        // 10. PERSPECTIVE TRANSFORM
        // =========================
        val transform = Imgproc.getPerspectiveTransform(pts, dst)

        if (transform.empty()) return null

        val result = Mat()

        Imgproc.warpPerspective(
            original,
            result,
            transform,
            Size(width, height)
        )

        // =========================
        // 11. MAT → BITMAP
        // =========================
        val output = Bitmap.createBitmap(
            result.cols(),
            result.rows(),
            Bitmap.Config.ARGB_8888
        )

        Utils.matToBitmap(result, output)
        if (output.width > output.height) {

            val matrix = android.graphics.Matrix()

            matrix.postRotate(90f)

            return Bitmap.createBitmap(
                output,
                0,
                0,
                output.width,
                output.height,
                matrix,
                true
            )
        }

        return output
    }

    // =========================
    // SORT 4 POINTS (SAFE)
    // =========================
    private fun sortPoints(
        src: MatOfPoint2f
    ): MatOfPoint2f {

        val pts = src.toArray()

        if (pts.size != 4)
            return src

        val sortedY =
            pts.sortedBy { it.y }

        val top =
            sortedY.take(2)
                .sortedBy { it.x }

        val bottom =
            sortedY.takeLast(2)
                .sortedBy { it.x }

        val tl = top[0]
        val tr = top[1]

        val bl = bottom[0]
        val br = bottom[1]

        return MatOfPoint2f(
            tl,
            tr,
            br,
            bl
        )
    }
    private fun distance(
        p1: Point,
        p2: Point
    ): Double {

        return kotlin.math.sqrt(
            (p1.x - p2.x) * (p1.x - p2.x) +
                    (p1.y - p2.y) * (p1.y - p2.y)
        )
    }
}