package cn.walmart.app.base;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;

public class FileWriteUtils {

    private static final String TAG = "FileUtils";
    // 将字符串写入到文本文件中
    public static void writeTxtToFile(String content ) {
        //生成文件夹之后，再生成文件，不然会出错
        makeFile();
        String mFilePath = "/sdcard/Download/" + "test.txt";
        // 每次写入时，都换行写
        String mContent = content + "\r\n";
        try {
            File file = new File(mFilePath);
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }
            RandomAccessFile mRandomAccessFile = new RandomAccessFile(file, "rw");
            mRandomAccessFile.seek(file.length());
            mRandomAccessFile.write(mContent.getBytes());
            mRandomAccessFile.close();
        } catch (Exception e) {

        }
    }
    //生成文件
    public static File makeFile( ) {
        File file = null;
        makeDirectory();
        try {
            file = new File("/sdcard/Download/" + "test.txt");
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {

        }
        return file;
    }
    //生成文件夹
    public static void makeDirectory() {
        File file = null;
        try {
            file = new File("/sdcard/Download/");
            if (!file.exists()) {
                file.mkdir();
            }
        } catch (Exception e) {

        }
    }

}
