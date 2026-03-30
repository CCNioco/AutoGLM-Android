package com.example.autoglm;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 无障碍服务
 * 实现各种自动化操作（点击、滑动、输入文字等）
 */
public class AutoAccessibilityService extends AccessibilityService {
    private static final String TAG = "AutoGLM_Action";

    private static AutoAccessibilityService instance;
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final HashMap<String, String> appCache = new HashMap<>();
    private boolean appLoaded = false;

    // 任务结束回调
    public interface OnTaskFinishListener {
        void onFinish(String message);
    }

    private static OnTaskFinishListener finishListener;

    public static void setOnTaskFinishListener(OnTaskFinishListener listener) {
        finishListener = listener;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        loadAllInstalledApps();
        Log.d(TAG, "无障碍服务已启动");
    }

    /**
     * 加载所有已安装应用
     */
    private void loadAllInstalledApps() {
        if (appLoaded) return;

        new Thread(() -> {
            PackageManager pm = getPackageManager();
            List<PackageInfo> packages = pm.getInstalledPackages(0);

            for (PackageInfo info : packages) {
                ApplicationInfo appInfo = info.applicationInfo;

                String appName = appInfo.loadLabel(pm).toString();
                String pkgName = appInfo.packageName;

                // 缓存：名字小写 → 包名（方便模糊匹配）
                appCache.put(appName.toLowerCase(), pkgName);
                appCache.put(pkgName.toLowerCase(), pkgName);
            }
            appLoaded = true;
            Log.d(TAG, "已加载全部APP：" + appCache.size() + " 个");
        }).start();
    }

    /**
     * 执行模型动作
     *
     * @param actionLine 动作指令字符串
     * @return 执行结果信息，null 表示成功或无额外信息
     */
    public static String execAction(String actionLine) {
        if (instance == null || actionLine == null || actionLine.isEmpty()) {
            Log.e(TAG, "服务未启动或指令为空");
            return null;
        }

        try {
            // 1. Tap 点击
            Pattern tapPattern = Pattern.compile("do\\(action=\"Tap\", element=\\[(\\d+),(\\d+)\\]");
            Matcher tapMatcher = tapPattern.matcher(actionLine);
            if (tapMatcher.find()) {
                int x = Integer.parseInt(tapMatcher.group(1)) * ScreenCapture.SCREEN_WIDTH / Constants.COORDINATE_BASE;
                int y = Integer.parseInt(tapMatcher.group(2)) * ScreenCapture.SCREEN_HEIGHT / Constants.COORDINATE_BASE;
                instance.tap(x, y);
                return null;
            }

            // 2. Swipe 滑动
            Pattern swipePattern = Pattern.compile("do\\(action=\"Swipe\", start=\\[(\\d+),(\\d+)\\], end=\\[(\\d+),(\\d+)\\]");
            Matcher swipeMatcher = swipePattern.matcher(actionLine);
            if (swipeMatcher.find()) {
                int x1 = Integer.parseInt(swipeMatcher.group(1)) * ScreenCapture.SCREEN_WIDTH / Constants.COORDINATE_BASE;
                int y1 = Integer.parseInt(swipeMatcher.group(2)) * ScreenCapture.SCREEN_HEIGHT / Constants.COORDINATE_BASE;
                int x2 = Integer.parseInt(swipeMatcher.group(3)) * ScreenCapture.SCREEN_WIDTH / Constants.COORDINATE_BASE;
                int y2 = Integer.parseInt(swipeMatcher.group(4)) * ScreenCapture.SCREEN_HEIGHT / Constants.COORDINATE_BASE;
                instance.swipe(x1, y1, x2, y2);
                return null;
            }

            // 3. Back 返回
            if (actionLine.contains("action=\"Back\"")) {
                instance.performGlobalAction(GLOBAL_ACTION_BACK);
                Log.d(TAG, "执行：返回");
                return null;
            }

            // 4. Home 主页
            if (actionLine.contains("action=\"Home\"")) {
                instance.performGlobalAction(GLOBAL_ACTION_HOME);
                Log.d(TAG, "执行：主页");
                return null;
            }

            // 5. Launch 启动应用
            Pattern launchPattern = Pattern.compile("do\\(action=\"Launch\", app=\"(.*?)\"\\)");
            Matcher launchMatcher = launchPattern.matcher(actionLine);
            if (launchMatcher.find()) {
                String appName = launchMatcher.group(1);
                boolean success = instance.launchApp(appName);
                return success ? null : "启动应用失败，不支持该APP";
            }

            // 6. Wait 等待
            Pattern waitPattern = Pattern.compile("do\\(action=\"Wait\", duration=\"(\\d+) seconds\"\\)");
            Matcher waitMatcher = waitPattern.matcher(actionLine);
            if (waitMatcher.find()) {
                int sec = Integer.parseInt(waitMatcher.group(1));
                new Thread(() -> {
                    try {
                        Thread.sleep(sec * 1000L);
                        Log.d(TAG, "等待完成：" + sec + "秒");
                    } catch (InterruptedException e) {
                        Log.e(TAG, "等待被中断", e);
                        Thread.currentThread().interrupt();
                    }
                }).start();
                return null;
            }

            // 7. Long Press 长按
            Pattern longPressPattern = Pattern.compile("do\\(action=\"Long Press\", element=\\[(\\d+),(\\d+)\\]");
            Matcher longPressMatcher = longPressPattern.matcher(actionLine);
            if (longPressMatcher.find()) {
                int x = Integer.parseInt(longPressMatcher.group(1)) * ScreenCapture.SCREEN_WIDTH / Constants.COORDINATE_BASE;
                int y = Integer.parseInt(longPressMatcher.group(2)) * ScreenCapture.SCREEN_HEIGHT / Constants.COORDINATE_BASE;
                instance.longPress(x, y);
                return null;
            }

            // 8. Double Tap 双击
            Pattern doubleTapPattern = Pattern.compile("do\\(action=\"Double Tap\", element=\\[(\\d+),(\\d+)\\]");
            Matcher doubleTapMatcher = doubleTapPattern.matcher(actionLine);
            if (doubleTapMatcher.find()) {
                int x = Integer.parseInt(doubleTapMatcher.group(1)) * ScreenCapture.SCREEN_WIDTH / Constants.COORDINATE_BASE;
                int y = Integer.parseInt(doubleTapMatcher.group(2)) * ScreenCapture.SCREEN_HEIGHT / Constants.COORDINATE_BASE;
                instance.doubleTap(x, y);
                return null;
            }

            // 9. finish 结束任务
            Pattern finishPattern = Pattern.compile("finish\\(message=\"([\\s\\S]*?)\"\\)");
            Matcher finishMatcher = finishPattern.matcher(actionLine);
            if (finishMatcher.find()) {
                String msg = finishMatcher.group(1);
                Log.d(TAG, "任务完成：" + msg);
                if (finishListener != null) {
                    finishListener.onFinish(msg);
                }
                return null;
            }

            // 10. Type 输入文字
            Pattern typePattern = Pattern.compile("do\\(action=\"Type\", text=\"(.*?)\"\\)");
            Matcher typeMatcher = typePattern.matcher(actionLine);
            if (typeMatcher.find()) {
                String text = typeMatcher.group(1);
                instance.inputText(text);
                return null;
            }

            // 11. Take_over 人工接管
            Pattern takeOverPattern = Pattern.compile("do\\(action=\"Take_over\", message=\"(.*?)\"\\)");
            Matcher takeOverMatcher = takeOverPattern.matcher(actionLine);
            if (takeOverMatcher.find()) {
                String message = takeOverMatcher.group(1);
                Log.d(TAG, "人工接管：" + message);
                if (finishListener != null) {
                    finishListener.onFinish(message);
                }
                return null;
            }

            Log.e(TAG, "无法识别的动作：" + actionLine);
            if (finishListener != null) {
                finishListener.onFinish("执行失败");
            }

        } catch (Exception e) {
            Log.e(TAG, "执行失败", e);
        }

        return null;
    }

    // ====================== 手势操作 ======================

    /**
     * 点击
     */
    private void tap(int x, int y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0, Constants.TAP_DURATION_MS));
        dispatchGestureWithCallback(builder.build(), "点击");
    }

    /**
     * 长按
     */
    private void longPress(int x, int y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0, Constants.LONG_PRESS_DURATION_MS));
        dispatchGestureWithCallback(builder.build(), "长按");
    }

    /**
     * 双击
     */
    private void doubleTap(int x, int y) {
        tap(x, y);
        mainHandler.postDelayed(() -> tap(x, y), Constants.DOUBLE_TAP_INTERVAL_MS);
        Log.d(TAG, "双击：x=" + x + ", y=" + y);
    }

    /**
     * 滑动
     */
    private void swipe(int x1, int y1, int x2, int y2) {
        Path path = new Path();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0, Constants.SWIPE_DURATION_MS));
        dispatchGestureWithCallback(builder.build(), "滑动");
    }

    /**
     * 发送手势并添加回调
     */
    private void dispatchGestureWithCallback(GestureDescription gesture, String actionName) {
        dispatchGesture(gesture, new GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription gestureDescription) {
                Log.d(TAG, actionName + "手势执行成功");
            }

            @Override
            public void onCancelled(GestureDescription gestureDescription) {
                Log.e(TAG, actionName + "手势执行取消");
            }
        }, null);
    }

    /**
     * 输入文字（使用剪贴板）
     */
    private void inputText(String text) {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) {
                Log.e(TAG, "无法获取剪贴板服务");
                return;
            }

            ClipData clip = ClipData.newPlainText("AutoGLM", text);
            clipboard.setPrimaryClip(clip);

            // 模拟系统粘贴
            Thread.sleep(Constants.INPUT_WAIT_MS);
            String cmd = "input keyevent KEYCODE_PASTE";
            Runtime.getRuntime().exec(cmd);

            Log.d(TAG, "输入文字：" + text);
        } catch (Exception e) {
            Log.e(TAG, "输入失败", e);
        }
    }

    /**
     * 查找最佳匹配的应用包名
     */
    private String findBestMatchPackage(String input) {
        if (appCache == null || appCache.isEmpty()) {
            loadAllInstalledApps();
            return null;
        }

        String cleanInput = input.trim().toLowerCase().replaceAll("\\s+", "");

        String bestMatchPackage = null;
        int bestScore = -1;

        for (String appKey : appCache.keySet()) {
            String cleanAppKey = appKey.trim().toLowerCase().replaceAll("\\s+", "");

            boolean contains = cleanAppKey.contains(cleanInput) || cleanInput.contains(cleanAppKey);

            if (contains) {
                int score = 1000 - cleanAppKey.length();

                if (score > bestScore) {
                    bestScore = score;
                    bestMatchPackage = appCache.get(appKey);
                }
            }
        }

        return bestMatchPackage;
    }

    /**
     * 启动应用
     */
    private boolean launchApp(String appName) {
        try {
            if (!appLoaded) loadAllInstalledApps();

            String packageName = findBestMatchPackage(appName);
            if (packageName == null) {
                Log.e(TAG, "未找到应用：" + appName);
                return false;
            }

            Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                Log.d(TAG, "已启动：" + appName + " → " + packageName);
            }
        } catch (Exception e) {
            Log.e(TAG, "启动失败", e);
            return false;
        }

        return true;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // 不需要处理无障碍事件
    }

    @Override
    public void onInterrupt() {
        Log.d(TAG, "无障碍服务被中断");
    }
}
