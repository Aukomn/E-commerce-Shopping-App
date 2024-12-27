package cn.walmart.app.wemutil;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.util.Base64;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 缓存工具类
 */
@SuppressWarnings("unchecked")
public class CacheUtil {

    /**
     * 保存配置文件
     *
     * @param context 上下文
     * @param key     要保存的key
     * @param value   保存的值
     */
    public static void savePrefs(Context context, String key, Object value) {

        if (TextUtils.isEmpty(key))
            return;
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences.Editor prefs = PreferenceManager.getDefaultSharedPreferences(context).edit();

        if (value instanceof Boolean) {

            prefs.putBoolean(key, (Boolean) value);
        } else if (value instanceof Integer) {

            prefs.putInt(key, (Integer) value);
        } else if (value instanceof String) {

            prefs.putString(key, (String) value);
        } else if (value instanceof Long) {

            prefs.putLong(key, (Long) value);
        } else if (value instanceof Float) {

            prefs.putFloat(key, (Float) value);
        } else {

            throw new UnsupportedOperationException();
        }

        prefs.apply();
    }

    //

    // //////////////////////////////加载配置文件中的信息////////////////////////////////
    public static String loadPrefsString(Context context, String key, String defValue) {
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString(key, defValue);
    }

    public static int loadPrefsInt(Context context, String key, int defValue) {
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getInt(key, defValue);
    }

    public static boolean loadPrefsBoolean(Context context, String key, boolean defValue) {
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean(key, defValue);
    }

    public static long loadPrefsLong(Context context, String key, long defValue) {
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);

        return prefs.getLong(key, defValue);
    }

    public static float loadPrefsFloat(Context context, String key, float defValue) {
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getFloat(key, defValue);
    }

    public static void removePrefs(Context context, String key) {
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        prefs.edit().remove(key).apply();
    }

    // 是否包含key
    public static boolean containsPrefs(Context context, String key) {
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.contains(key);
    }

    //保存对象
    public static void saveObject(Context context, String key, Serializable object) {

        if (TextUtils.isEmpty(key))
            return;
        key = AppUtil.getAppPackageName(context) + "." + key;
        SharedPreferences.Editor prefs = PreferenceManager.getDefaultSharedPreferences(context).edit();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(object);
            String temp = new String(Base64.encode(baos.toByteArray(), Base64.DEFAULT));
            prefs.putString(key, temp);
            prefs.apply();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public static <T extends Object> T getObject(Context context, String key) {

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);

        key = AppUtil.getAppPackageName(context) + "." + key;
        String temp = prefs.getString(key, "");

        ByteArrayInputStream bais = new ByteArrayInputStream(Base64.decode(temp.getBytes(), Base64.DEFAULT));
        T object = null;

        try {
            ObjectInputStream ois = new ObjectInputStream(bais);
            object = (T) ois.readObject();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return object;
    }

    // 删除缓存目录
    public static void deleteCacheFolder(@NonNull Context context, final Runnable runnable) {
        final String folder = FileUtil.getImageCacheFolder(context);
        new Thread() {
            @Override
            public void run() {
                FileUtil.deleteAllFiles(new File(folder));
                clearAllCache(context);
                Glide.get(context).clearDiskCache();
                ThreadUtil.runOnMainThread(runnable);
            }
        }.start();
    }

    // 获取缓存大小
    public static void getCacheSize(final Context context, final OnCacheHandler onCacheHander) {
        final String folder = FileUtil.getImageCacheFolder(context);
        new Thread() {
            @Override
            public void run() {
                final String size = Formatter.formatFileSize(context, FileUtil.getFileSize(new File(folder)));
                if (onCacheHander != null) {
                    ThreadUtil.runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            onCacheHander.onGetCacheSize(size);
                        }
                    });
                }
            }
        }.start();
    }

    public static void getCacheSize2(final Context context, final OnCacheHandler onCacheHander) {
        final String folder = FileUtil.getImageCacheFolder(context);
        new Thread() {
            @Override
            public void run() {
                if (onCacheHander != null) {
                    ThreadUtil.runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            onCacheHander.onGetCacheSize(FileUtil.getFileSize(new File(folder)));
                        }
                    });
                }
            }
        }.start();
    }

    public static String getTotalCacheSize(Context context) throws Exception {
        long cacheSize = getFolderSize(context.getCacheDir());
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            cacheSize += getFolderSize(context.getExternalCacheDir());
        }
        return getFormatSize(cacheSize);
    }

    public static long getFolderSize(File file) throws Exception {
        long size = 0;
        try {
            File[] fileList = file.listFiles();
            for (int i = 0; i < fileList.length; i++) {
                // 如果下面还有文件
                if (fileList[i].isDirectory()) {
                    size = size + getFolderSize(fileList[i]);
                } else {
                    size = size + fileList[i].length();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

    /**
     * 格式化单位
     */
    public static String getFormatSize(double size) {
        double kiloByte = size / 1024;
        if (kiloByte < 1) {
//            return size + "Byte";
            return "0K";
        }

        double megaByte = kiloByte / 1024;
        if (megaByte < 1) {
            BigDecimal result1 = new BigDecimal(Double.toString(kiloByte));
            return result1.setScale(2, RoundingMode.HALF_UP)
                    .toPlainString() + "KB";
        }

        double gigaByte = megaByte / 1024;
        if (gigaByte < 1) {
            BigDecimal result2 = new BigDecimal(Double.toString(megaByte));
            return result2.setScale(2, RoundingMode.HALF_UP)
                    .toPlainString() + "MB";
        }

        double teraBytes = gigaByte / 1024;
        if (teraBytes < 1) {
            BigDecimal result3 = new BigDecimal(Double.toString(gigaByte));
            return result3.setScale(2, RoundingMode.HALF_UP)
                    .toPlainString() + "GB";
        }
        BigDecimal result4 = new BigDecimal(teraBytes);
        return result4.setScale(2, RoundingMode.HALF_UP).toPlainString()
                + "TB";
    }

    /**
     * 清除缓存
     */
    public static void clearAllCache(Context context) {
        deleteDir(context.getCacheDir());
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            deleteDir(context.getExternalCacheDir());
        }
    }

    private static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
            }
        }
        return dir.delete();
    }

    public interface OnCacheHandler {
        //获取缓存大小
        void onGetCacheSize(String size);

        void onGetCacheSize(long size);
    }
}
