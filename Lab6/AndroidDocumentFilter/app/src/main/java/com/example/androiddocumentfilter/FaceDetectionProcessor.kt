package com.example.androiddocumentfilter

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.CascadeClassifier
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

/**
 * Processor xử lý nhận diện khuôn mặt bằng OpenCV CascadeClassifier.
 */
class FaceDetectionProcessor(private val context: Context) {
    private val TAG = "FaceDetectionProcessor"
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var faceCascade: CascadeClassifier? = null

    init {
        loadCascadeModel()
    }

    private fun loadCascadeModel() {
        try {
            // OpenCV CascadeClassifier cần đường dẫn file vật lý trên storage.
            // Do đó ta cần copy file từ raw resource ra bộ nhớ trong (Internal Storage).
            val cascadeDir = context.getDir("cascade", Context.MODE_PRIVATE)
            val cascadeFile = File(cascadeDir, "haarcascade_frontalface_default.xml")

            if (!cascadeFile.exists()) {
                val inputStream = context.resources.openRawResource(
                    context.resources.getIdentifier("haarcascade_frontalface_default", "raw", context.packageName)
                )
                val outputStream = FileOutputStream(cascadeFile)
                val buffer = ByteArray(4096)
                var bytesRead: Int
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                }
                inputStream.close()
                outputStream.close()
            }

            faceCascade = CascadeClassifier(cascadeFile.absolutePath)
            if (faceCascade?.empty() == true) {
                Log.e(TAG, "Failed to load cascade classifier")
                faceCascade = null
            } else {
                Log.d(TAG, "Cascade classifier loaded from ${cascadeFile.absolutePath}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading cascade model: ${e.message}")
        }
    }

    /**
     * Thực hiện nhận diện khuôn mặt.
     * @param input Bitmap đầu vào.
     * @param onSuccess Callback khi thành công, trả về Bitmap đã vẽ rectangle và số lượng mặt.
     * @param onError Callback khi có lỗi.
     */
    fun detectFaces(
        input: Bitmap,
        onSuccess: (Bitmap, Int) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        if (input.isRecycled) {
            onError(IllegalArgumentException("Input bitmap is recycled"))
            return
        }

        if (faceCascade == null) {
            onError(IllegalStateException("CascadeClassifier is not initialized. Check if haarcascade_frontalface_default.xml is in res/raw/"))
            return
        }

        executor.execute {
            try {
                // 1. Chuyển Bitmap sang Mat
                val src = Mat()
                Utils.bitmapToMat(input, src)

                // 2. Chuyển sang ảnh xám để xử lý nhanh hơn và chính xác hơn cho Haar
                val gray = Mat()
                Imgproc.cvtColor(src, gray, Imgproc.COLOR_RGBA2GRAY)

                // 3. Cân bằng Histogram để cải thiện độ tương phản (quan trọng cho detection)
                Imgproc.equalizeHist(gray, gray)

                // 4. Nhận diện mặt đa quy mô (Multi-scale)
                val faces = MatOfRect()
                faceCascade?.detectMultiScale(
                    gray,
                    faces,
                    1.1,      // scaleFactor: tỉ lệ giảm kích thước ảnh sau mỗi lần quét
                    3,        // minNeighbors: số lượng vùng cạnh nhau cùng detect được mặt
                    0,        // flags: không dùng trong API mới
                    Size(30.0, 30.0), // minSize: kích thước mặt tối thiểu
                    Size()    // maxSize: không giới hạn
                )

                val facesArray = faces.toArray()
                val faceCount = facesArray.size

                // 5. Vẽ rectangle quanh các khuôn mặt detect được
                // Độ dày nét vẽ adaptive theo kích thước ảnh
                val thickness = (input.width / 200).coerceAtLeast(2)
                for (rect in facesArray) {
                    Imgproc.rectangle(
                        src,
                        rect.tl(),
                        rect.br(),
                        Scalar(0.0, 255.0, 0.0, 255.0), // Màu xanh lá (Green)
                        thickness
                    )
                }

                // 6. Convert Mat về Bitmap kết quả
                val resultBitmap = Bitmap.createBitmap(input.width, input.height, Bitmap.Config.ARGB_8888)
                Utils.matToBitmap(src, resultBitmap)

                // Giải phóng Mat
                src.release()
                gray.release()
                faces.release()

                mainHandler.post { onSuccess(resultBitmap, faceCount) }
            } catch (e: Exception) {
                Log.e(TAG, "Face detection error: ${e.message}")
                mainHandler.post { onError(e) }
            }
        }
    }
}
