export const monitorConfig = {
    appCode: 'TERMINAL_WEB',
    sdkVersion: '1.0.0',
    releaseVersion: import.meta.env.VITE_APP_RELEASE || 'local',
    performanceSampleRate: Number(import.meta.env.VITE_MONITOR_PERFORMANCE_SAMPLE_RATE || 0.2),
    flushInterval: 5000,
    batchSize: 20,
    maxPayloadBytes: 64 * 1024,
    maxRetries: 3
}
