package com.example.taskcatcher;

/** 修改为目标 App 的包名及关键词 **/
public final class Const {
    public static final String TARGET_PKG = "com.target.publisher";   // 目标发布任务 App 包名
    public static final String[] KEYWORDS = {"新任务", "抢单", "发布任务"}; // 过滤关键词

    // 自动下拉刷新间隔 (毫秒)
    public static final long REFRESH_INTERVAL_MS = 5000; // 5 秒
}
