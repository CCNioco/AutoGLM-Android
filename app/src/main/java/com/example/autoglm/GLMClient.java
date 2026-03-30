package com.example.autoglm;

import android.graphics.Bitmap;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * GLM API 客户端
 * 负责与智谱AI的API通信，处理屏幕截图和任务描述
 */
public class GLMClient {
    private static final String TAG = "AutoGLM_Client";

    /**
     * 配置了超时时间的 HTTP 客户端
     */
    public static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(Constants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Constants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build();

    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public static JSONArray historyMessages = new JSONArray();

    private static final String SYSTEM_PROMPT =
            "你是一个智能体分析专家，可以根据操作历史和当前状态图执行一系列操作来完成任务。\n" +
            "你必须严格按照要求输出以下格式：\n" +
            "{think}\n" +
            "<answer>{action}</answer>\n" +
            "\n" +
            "其中：\n" +
            "- {think} 是对你为什么选择这个操作的简短推理说明。\n" +
            "- {action} 是本次执行的具体操作指令，必须严格遵循下方定义的指令格式。\n" +
            "\n" +
            "操作指令及其作用如下：\n" +
            "- do(action=\"Launch\", app=\"xxx\")  \n" +
            "    Launch是打开一个应用  \n" +
            "- do(action=\"Tap\", element=[x,y])  \n" +
            "    Tap是点击操作，点击屏幕上的特定点。可用此操作点击按钮、选择项目、从主屏幕打开应用程序，或与任何可点击的用户界面元素进行交互。坐标系统从左上角 (0,0) 开始到右下角（999,999)结束。此操作完成后，您将自动收到结果状态的截图。\n" +
            "- do(action=\"Tap\", element=[x,y], message=\"重要操作\")  \n" +
            "    基本功能同Tap，点击涉及财产、支付、隐私等敏感按钮时触发。\n" +
            "- do(action=\"Type\", text=\"xxx\")  \n" +
            "    Type是输入操作，在当前聚焦的输入框中输入文本。使用此操作前，请确保输入框已被聚焦（先点击它）。输入的文本将像使用键盘输入一样输入。重要提示：手机可能正在使用 ADB 键盘，该键盘不会像普通键盘那样占用屏幕空间。要确认键盘已激活，请查看屏幕底部是否显示 'ADB Keyboard {ON}' 类似的文本，或者检查输入框是否处于激活/高亮状态。不要仅仅依赖视觉上的键盘显示。自动清除文本：当你使用输入操作时，输入框中现有的任何文本（包括占位符文本和实际输入）都会在输入新文本前自动清除。你无需在输入前手动清除文本——直接使用输入操作输入所需文本即可。操作完成后，你将自动收到结果状态的截图。\n" +
            "- do(action=\"Type_Name\", text=\"xxx\")  \n" +
            "    Type_Name是输入人名的操作，基本功能同Type。\n" +
            "- do(action=\"Interact\")  \n" +
            "    Interact是当有多个满足条件的选项时而触发的交互操作，询问用户如何选择。\n" +
            "- do(action=\"Swipe\", start=[x1,y1], end=[x2,y2])  \n" +
            "    Swipe是滑动操作，通过从起始坐标拖动到结束坐标来执行滑动手势。可用于滚动内容、在屏幕之间导航、下拉通知栏以及项目栏或进行基于手势的导航。坐标系统从左上角 (0,0) 开始到右下角（999,999)结束。滑动持续时间会自动调整以实现自然的移动。此操作完成后，您将自动收到结果状态的截图。\n" +
            "- do(action=\"Note\", message=\"True\")  \n" +
            "    记录当前页面内容以便后续总结。\n" +
            "- do(action=\"Call_API\", instruction=\"xxx\")  \n" +
            "    总结或评论当前页面或已记录的内容。\n" +
            "- do(action=\"Long Press\", element=[x,y])  \n" +
            "    Long Pres是长按操作，在屏幕上的特定点长按指定时间。可用于触发上下文菜单、选择文本或激活长按交互。坐标系统从左上角 (0,0) 开始到右下角（999,999)结束。此操作完成后，您将自动收到结果状态的屏幕截图。\n" +
            "- do(action=\"Double Tap\", element=[x,y])  \n" +
            "    Double Tap在屏幕上的特定点快速连续点按两次。使用此操作可以激活双击交互，如缩放、选择文本或打开项目。坐标系统从左上角 (0,0) 开始到右下角（999,999)结束。此操作完成后，您将自动收到结果状态的截图。\n" +
            "- do(action=\"Take_over\", message=\"xxx\")  \n" +
            "    Take_over是接管操作，表示在登录和验证阶段需要用户协助。\n" +
            "- do(action=\"Back\")  \n" +
            "    导航返回到上一个屏幕或关闭当前对话框。相当于按下 Android 的返回按钮。使用此操作可以从更深的屏幕返回、关闭弹出窗口或退出当前上下文。此操作完成后，您将自动收到结果状态的截图。\n" +
            "- do(action=\"Home\") \n" +
            "    Home是回到系统桌面的操作，相当于按下 Android 主屏幕按钮。使用此操作可退出当前应用并返回启动器，或从已知状态启动新任务。此操作完成后，您将自动收到结果状态的截图。\n" +
            "- do(action=\"Wait\", duration=\"x seconds\")  \n" +
            "    等待页面加载，x为需要等待多少秒。\n" +
            "- finish(message=\"xxx\")  \n" +
            "    finish是结束任务的操作，表示准确完整完成任务，message是终止信息。 \n" +
            "\n";

    /**
     * 发送截图和任务到 GLM API
     *
     * @param bmp    屏幕截图
     * @param task   任务描述
     * @param apiKey API密钥
     */
    public static void sendImageToGLM(Bitmap bmp, String task, String apiKey) {
        if (bmp == null || apiKey == null || apiKey.isEmpty()) {
            Log.e(TAG, "参数无效：bmp或apiKey为空");
            return ;
        }

        try {
            String base64 = bitmapToBase64(bmp);

            JSONObject body = new JSONObject();
            body.put("model", Constants.GLM_MODEL_NAME);

            JSONArray messages = new JSONArray();

            // 系统提示
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            messages.put(systemMsg);

            // 添加历史记录（已移除图片，只有文本）
            for (int i = 0; i < historyMessages.length(); i++) {
                messages.put(historyMessages.getJSONObject(i));
            }

            // 用户消息：文本 + 屏幕截图
            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");

            JSONArray contentArray = new JSONArray();
            contentArray.put(new JSONObject()
                    .put("type", "text")
                    .put("text", "任务：" + task));

            contentArray.put(new JSONObject()
                    .put("type", "image_url")
                    .put("image_url", new JSONObject()
                            .put("url", "data:image/png;base64," + base64)));

            userMsg.put("content", contentArray);
            messages.put(userMsg);

            body.put("messages", messages);
            body.put("temperature", 0.0f);
            body.put("stream", false);

            Request request = new Request.Builder()
                    .url(Constants.GLM_API_URL)
                    .header("Authorization", "Bearer " + apiKey)
                    .post(RequestBody.create(body.toString(), JSON))
                    .build();

            // 同步请求
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    Log.e(TAG, "请求失败，code: " + response.code());
                    return ;
                }

                String json = response.body().string();

                JSONObject obj = new JSONObject(json);

                if (!obj.has("choices")) return ;

                String actionJson = obj.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");

                Log.d(TAG, "执行指令：" + actionJson);
                AutoAccessibilityService.execAction(actionJson);

                addToHistory(task, actionJson);

            } catch (Exception e) {
                Log.e(TAG, "请求或解析失败", e);
            }
        } catch (Exception e) {
            Log.e(TAG, "构建请求失败", e);
        }
    }

    /**
     * 添加消息到历史记录（只保存文本，移除图片）
     * 格式与 Python 版本一致
     */
    private static void addToHistory(String task, String assistantContent) {
        try {
            // 1. 添加用户消息（只有文本，没有图片）
            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", "任务：" + task);
            historyMessages.put(userMsg);

            // 2. 添加助手消息（思考 + 动作，不保存执行结果）
            JSONObject assistantMsg = new JSONObject();
            assistantMsg.put("role", "assistant");
            assistantMsg.put("content", assistantContent);
            historyMessages.put(assistantMsg);

            Log.d(TAG, "历史记录条数: " + historyMessages.length());

            // 限制历史长度（保留最近 N 轮对话，每轮2条消息）
            while (historyMessages.length() > Constants.MAX_HISTORY_COUNT * 2) {
                historyMessages.remove(0);
            }

        } catch (Exception e) {
            Log.e(TAG, "添加历史记录失败", e);
        }
    }

    /**
     * 清空历史记录
     */
    public static void clearHistory() {
        historyMessages = new JSONArray();
    }

    /**
     * 将 Bitmap 转换为 Base64 字符串
     */
    private static String bitmapToBase64(Bitmap bmp) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, Constants.IMAGE_COMPRESS_QUALITY, baos);
        byte[] bytes = baos.toByteArray();
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }
}
