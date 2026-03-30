package com.example.autoglm;

/**
 * 全局常量管理类
 * 统一管理项目中的常量定义，便于维护和修改
 */
public final class Constants {

    private Constants() {
        // 私有构造函数，防止实例化
    }

    // ==================== 坐标系统 ====================
    /**
     * GLM模型使用的坐标系统基数 (0-999)
     * 用于将模型返回的坐标转换为实际屏幕坐标
     */
    public static final int COORDINATE_BASE = 1000;

    // ==================== 时间相关 ====================
    /**
     * 任务循环间隔时间（毫秒）
     */
    public static final long TASK_INTERVAL_MS = 1500;

    /**
     * 双击间隔时间（毫秒）
     */
    public static final long DOUBLE_TAP_INTERVAL_MS = 100;

    /**
     * 输入前等待时间（毫秒）
     */
    public static final long INPUT_WAIT_MS = 100;

    // ==================== 手势持续时间 ====================
    /**
     * 点击手势持续时间（毫秒）
     */
    public static final long TAP_DURATION_MS = 100;

    /**
     * 长按手势持续时间（毫秒）
     */
    public static final long LONG_PRESS_DURATION_MS = 600;

    /**
     * 滑动手势持续时间（毫秒）
     */
    public static final long SWIPE_DURATION_MS = 500;

    // ==================== 图片处理 ====================
    /**
     * 图片压缩质量 (0-100)
     */
    public static final int IMAGE_COMPRESS_QUALITY = 70;

    // ==================== 网络配置 ====================
    /**
     * 网络连接超时时间（秒）
     */
    public static final int CONNECT_TIMEOUT_SECONDS = 30;

    /**
     * 网络读取超时时间（秒）
     */
    public static final int READ_TIMEOUT_SECONDS = 60;

    /**
     * 网络写入超时时间（秒）
     */
    public static final int WRITE_TIMEOUT_SECONDS = 60;

    // ==================== API 配置 ====================
    /**
     * GLM API 地址
     */
    public static final String GLM_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";

    /**
     * GLM 模型名称
     */
    public static final String GLM_MODEL_NAME = "autoglm-phone";

    // ==================== 历史记录 ====================
    /**
     * 最大历史消息数量
     */
    public static final int MAX_HISTORY_COUNT = 15;

    // ==================== SharedPreferences ====================
    /**
     * SharedPreferences 文件名
     */
    public static final String PREFS_NAME = "autoglm_prefs";

    /**
     * API Key 存储键名
     */
    public static final String PREF_API_KEY = "your api-key";

    // ==================== 通知配置 ====================
    /**
     * 通知ID
     */
    public static final int NOTIFICATION_ID = 1001;

    /**
     * 通知渠道ID
     */
    public static final String NOTIFICATION_CHANNEL_ID = "autoglm_capture";

    // ==================== 请求码 ====================
    /**
     * 截图权限请求码
     */
    public static final int REQUEST_SCREEN_CAPTURE = 100;
}
