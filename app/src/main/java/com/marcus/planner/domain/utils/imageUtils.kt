package com.marcus.planner.domain.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import android.util.Base64

fun Context.imageUriToBitmap(uri: Uri): Bitmap? =
    try {
        val contentResolver = this.contentResolver
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P){
            val source = ImageDecoder.createSource(contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        }else{
            MediaStore.Images.Media.getBitmap(contentResolver, uri)
        }
    }catch (_: Exception){
        null
    }

fun imageBitmapToBase64(bitmap: Bitmap) : String{
    val byteArrayOutput = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.WEBP, 50, byteArrayOutput)

    val byteArray = byteArrayOutput.toByteArray()
    return Base64.encodeToString(byteArray, Base64.DEFAULT)
}

fun imageBase64ToBitmap(base64: String) : Bitmap?{
    try {
        val decodeBytes = Base64.decode(base64, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(decodeBytes, 0, decodeBytes.size)
    }catch (_: Exception){
        return null
    }
}
