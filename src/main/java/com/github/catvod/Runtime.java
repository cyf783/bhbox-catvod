package com.github.catvod;

import android.app.Activity;
import android.content.Context;

import com.github.catvod.net.Net;
import com.github.catvod.utils.Task;

import java.lang.ref.WeakReference;

import java9.util.concurrent.CompletableFuture;
import java9.util.function.BiFunction;
import java9.util.function.Consumer;
import java9.util.function.Function;
import java9.util.function.Supplier;

public class Runtime {

    private volatile Supplier<Activity> activity;
    private volatile Consumer<String> toast;
    private volatile BiFunction<String, Function<String, CompletableFuture<String>>, CompletableFuture<String>> dialog;
    private volatile Function<String, Boolean> openWeb;
    private volatile Net.Cookies cookies;
    private volatile Supplier<String> userAgent;
    private volatile Supplier<String> serverAddress;
    private WeakReference<Context> context;

    private static Runtime get() {
        return Loader.INSTANCE;
    }

    public static void set(Context context) {
        get().context = new WeakReference<>(context);
    }

    public static Context context() {
        return get().context.get();
    }

    public static void setActivity(Supplier<Activity> activity) {
        get().activity = activity;
    }

    public static Activity activity() {
        Supplier<Activity> supplier = get().activity;
        Activity activity = supplier == null ? null : supplier.get();
        return activity == null || activity.isFinishing() || activity.isDestroyed() ? null : activity;
    }

    public static void setToast(Consumer<String> toast) {
        get().toast = toast;
    }

    public static void toast(String text) {
        get().toast.accept(text);
    }

    public static void setDialog(BiFunction<String, Function<String, CompletableFuture<String>>, CompletableFuture<String>> dialog) {
        get().dialog = dialog;
    }

    public static CompletableFuture<String> dialog(String options, Function<String, CompletableFuture<String>> callback) {
        BiFunction<String, Function<String, CompletableFuture<String>>, CompletableFuture<String>> dialog = get().dialog;
        if (dialog == null) return Task.failedFuture(new UnsupportedOperationException("Dialog requires a compatible App"));
        return dialog.apply(options, callback);
    }

    public static void setOpenWeb(Function<String, Boolean> openWeb) {
        get().openWeb = openWeb;
    }

    public static boolean openWeb(String options) {
        Function<String, Boolean> openWeb = get().openWeb;
        return openWeb != null && openWeb.apply(options);
    }

    /** 蜘蛛 cookie 提供者（WebView CookieManager 共享登录态）：宿主注入，缺省返回空。 */
    public static void setCookies(Net.Cookies cookies) {
        get().cookies = cookies;
    }

    public static Net.Cookies cookies() {
        return get().cookies;
    }

    /** WebView 默认 UA：宿主注入，缺省返回空串。 */
    public static void setUserAgent(Supplier<String> userAgent) {
        get().userAgent = userAgent;
    }

    public static String userAgent() {
        Supplier<String> userAgent = get().userAgent;
        return userAgent == null ? "" : userAgent.get();
    }

    /** 本地服务地址（SpiderApi.getAddress 使用）：宿主注入，缺省返回空串。 */
    public static void setServerAddress(Supplier<String> serverAddress) {
        get().serverAddress = serverAddress;
    }

    public static String serverAddress() {
        Supplier<String> supplier = get().serverAddress;
        return supplier == null ? "" : supplier.get();
    }

    private static class Loader {
        static volatile Runtime INSTANCE = new Runtime();
    }
}
