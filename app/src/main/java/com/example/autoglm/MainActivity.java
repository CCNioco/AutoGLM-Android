package com.example.autoglm;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * 主界面 Activity
 * 提供用户输入指令的UI界面，管理API Key配置，控制自动化任务的启动和停止
 */
public class MainActivity extends AppCompatActivity {
    private static final String TAG = "AutoGLM_Main";

    // 界面组件
    private EditText taskInput;
    private Button btnSend, btnSettings, btnClear;
    private RecyclerView recyclerChat;
    private ChatAdapter chatAdapter;

    // API Key（从 SharedPreferences 读取）
    private String apiKey;

    // 核心组件
    private ScreenCapture screenCapture;
    private SharedPreferences prefs;
    private HistoryDatabase historyDb;

    // 运行状态
    public static boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化 SharedPreferences
        prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        loadApiKey();

        // 绑定界面组件
        initViews();

        // 启动前台服务
        startForegroundServiceIfNeeded();

        // 权限检查
        checkPermissions();

        // 申请截图权限
        requestScreenCapturePermission();

        // 设置按钮监听
        setupButtonListeners();
    }

    /**
     * 初始化界面组件
     */
    private void initViews() {
        taskInput = findViewById(R.id.task_input);
        btnSend = findViewById(R.id.start_btn);
        btnSettings = findViewById(R.id.btn_settings);
        btnClear = findViewById(R.id.btn_clear);
        recyclerChat = findViewById(R.id.recycler_chat);

        screenCapture = new ScreenCapture(this);
        historyDb = new HistoryDatabase(this);

        // 设置 RecyclerView
        chatAdapter = new ChatAdapter();
        recyclerChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerChat.setAdapter(chatAdapter);
    }

    /**
     * 从 SharedPreferences 加载 API Key
     */
    private void loadApiKey() {
        apiKey = prefs.getString(Constants.PREF_API_KEY, "");
    }

    /**
     * 保存 API Key 到 SharedPreferences
     */
    private void saveApiKey(String key) {
        apiKey = key;
        prefs.edit().putString(Constants.PREF_API_KEY, key).apply();
    }

    /**
     * 启动前台服务
     */
    private void startForegroundServiceIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent serviceIntent = new Intent(this, CaptureForegroundService.class);
            startForegroundService(serviceIntent);
        }
    }

    /**
     * 检查必要权限
     */
    private void checkPermissions() {
        if (!hasAllPermissions()) {
            openAllPermissionSettings();
        }
    }

    /**
     * 申请截图权限
     */
    private void requestScreenCapturePermission() {
        MediaProjectionManager manager = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        startActivityForResult(manager.createScreenCaptureIntent(), Constants.REQUEST_SCREEN_CAPTURE);
    }

    /**
     * 设置按钮监听器
     */
    private void setupButtonListeners() {
        btnSettings.setOnClickListener(v -> showApiKeyDialog());
        btnSend.setOnClickListener(v -> handleSendButtonClick());
        btnClear.setOnClickListener(v -> showClearHistoryDialog());
        loadHistory();
    }

    /**
     * 加载历史记录
     */
    private void loadHistory() {
        chatAdapter.setMessages(historyDb.getAllMessages());
        scrollToBottom();
    }

    /**
     * 显示清除历史记录确认对话框
     */
    private void showClearHistoryDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.clear_history)
                .setMessage(R.string.clear_history_confirm)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    historyDb.clearAll();
                    chatAdapter.clear();
                    Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * 处理发送按钮点击
     */
    private void handleSendButtonClick() {
        if (isRunning) {
            stopTask();
            return;
        }

        if (apiKey.isEmpty()) {
            Toast.makeText(this, R.string.please_config_api_key, Toast.LENGTH_SHORT).show();
            return;
        }

        String task = taskInput.getText().toString().trim();
        if (task.isEmpty()) {
            Toast.makeText(this, R.string.please_input_command, Toast.LENGTH_SHORT).show();
            return;
        }

        startTask(task);
    }

    /**
     * 停止任务
     */
    private void stopTask() {
        isRunning = false;
        addMessage(ChatMessage.TYPE_ASSISTANT, getString(R.string.task_stopped));
        btnSend.setText(R.string.send);
    }

    /**
     * 开始执行任务
     */
    private void startTask(String task) {
        isRunning = true;
        btnSend.setText(R.string.executing);

        taskInput.setText("");
        addMessage(ChatMessage.TYPE_USER, task);

        // 设置任务完成回调
        AutoAccessibilityService.setOnTaskFinishListener(message -> {
            isRunning = false;
            runOnUiThread(() -> {
                btnSend.setText(R.string.send);
                addMessage(ChatMessage.TYPE_ASSISTANT, getString(R.string.task_completed, message));
                Toast.makeText(MainActivity.this, R.string.task_completed_toast, Toast.LENGTH_SHORT).show();
            });
        });

        goToHome();
        GLMClient.clearHistory();

        // 启动任务执行线程
        startTaskExecutionThread(task);
    }

    /**
     * 启动任务执行线程
     */
    private void startTaskExecutionThread(String task) {
        new Thread(() -> {
            while (isRunning) {
                try {
                    Thread.sleep(Constants.TASK_INTERVAL_MS);

                    android.graphics.Bitmap bmp = screenCapture.capture();
                    if (bmp != null) {
                        addMessage(ChatMessage.TYPE_ASSISTANT, getString(R.string.ai_thinking));
                        GLMClient.sendImageToGLM(bmp, task, apiKey);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "任务执行失败", e);
                    isRunning = false;
                    runOnUiThread(() -> {
                        btnSend.setText(R.string.send);
                        addMessage(ChatMessage.TYPE_ASSISTANT, getString(R.string.task_failed));
                    });
                }
            }
        }).start();
    }

    /**
     * 显示 API Key 配置弹窗
     */
    private void showApiKeyDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_api_key, null);
        EditText input = view.findViewById(R.id.api_key_input);
        input.setText(apiKey);

        new AlertDialog.Builder(this)
                .setTitle(R.string.api_key_config)
                .setView(view)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String newKey = input.getText().toString().trim();
                    saveApiKey(newKey);
                    Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * 添加消息到聊天区域
     */
    private void addMessage(int type, String content) {
        // 保存到数据库
        historyDb.addMessage(type, content);

        runOnUiThread(() -> {
            chatAdapter.addMessage(new ChatMessage(type, content));
            scrollToBottom();
        });
    }

    /**
     * 滚动到底部
     */
    private void scrollToBottom() {
        recyclerChat.postDelayed(() -> {
            if (chatAdapter.getItemCount() > 0) {
                recyclerChat.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
            }
        }, 100);
    }

    /**
     * 检查是否拥有所有必要权限
     */
    private boolean hasAllPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) return false;

            android.os.PowerManager pm = (android.os.PowerManager) getSystemService(POWER_SERVICE);
            if (!pm.isIgnoringBatteryOptimizations(getPackageName())) return false;
        }
        return true;
    }

    /**
     * 打开权限设置页面
     */
    private void openAllPermissionSettings() {
        Log.d(TAG, "缺少权限，打开设置页面");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent battery = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
            startActivity(battery);
        }

        Intent accessibility = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        startActivity(accessibility);
    }

    /**
     * 返回桌面
     */
    private void goToHome() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.REQUEST_SCREEN_CAPTURE && resultCode == RESULT_OK) {
            screenCapture.init(resultCode, data);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 停止任务
        isRunning = false;

        // 释放截图资源
        if (screenCapture != null) {
            screenCapture.release();
        }

        // 停止前台服务
        Intent serviceIntent = new Intent(this, CaptureForegroundService.class);
        stopService(serviceIntent);
    }
}
