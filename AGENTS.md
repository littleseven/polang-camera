# Polang Camera

独立相机与端侧美颜项目。仓库不包含 PoLang 的相册整理、账号、服务端或聊天平台。

## 边界

- Android 相机位于 `androidApp/.../features/camera/`。
- iOS 相机位于 `iosApp/PoLang/Features/Camera/`。
- 美颜契约和实现位于 `engines/`；新项目使用最小 `core` 契约层，不复制 PoLang 的 Agent 编排层。
- 所有媒体处理保持端侧；不得上传用户照片、视频或人脸数据。
- 新项目使用全新历史；不引入原项目的签名、凭据、模型缓存、构建产物或用户数据。

## 验证

- Android：`./gradlew :androidApp:testDebugUnitTest :androidApp:assembleDebug`
- iOS：`xcodegen generate && pod install`，再用 `PoLangCamera.xcworkspace` 的 `PoLangCamera` / `PoLangCameraUnitTests` scheme 编译。
- MNN framework 仅支持真机 arm64，模拟器链接失败需要明确报告。
