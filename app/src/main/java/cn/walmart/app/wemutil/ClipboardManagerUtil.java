package cn.walmart.app.wemutil;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import java.util.ArrayList;
import java.util.List;

public class ClipboardManagerUtil {


    public static List<String> getClipboardStrs(Context context) {
        List<String> lists = new ArrayList<>();
        // 获取ClipboardManager系统服务
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);

        // 检查剪切板是否有内容
        if (clipboard.hasPrimaryClip()) {
            ClipData clip = clipboard.getPrimaryClip();
            if(clip == null){
                return lists;
            }
            int count = clip.getItemCount();
            // 遍历剪切板内容
            for (int i = 0; i < count; i++) {
                ClipData.Item item = clip.getItemAt(i);
                CharSequence paste = item.coerceToText(context);
                lists.add(paste.toString());
                // 打印剪切板的内容
                System.out.println(paste);
            }
        }
        return lists;
    }

    /**
     * 清空剪切板第一条
     * @param context
     * @return
     */
    public static void clearFirstClipboard(Context context) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = clipboard.getPrimaryClip();
        if (clip != null && clip.getItemCount() > 0) {
            clipboard.setPrimaryClip(ClipData.newPlainText(null, ""));
            if (clipboard.hasPrimaryClip()) {
                clipboard.getPrimaryClip().getItemAt(0).getText();
            }
        }
    }
}