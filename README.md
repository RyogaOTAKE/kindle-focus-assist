# ReadReturn

Kindle読書中にSNSや動画アプリへ反射的に移動してしまう行動を、
強制ではなく「問いかけ」でやさしくリマインドする個人用Androidアプリです。

## 主な機能
- Kindleが前面に来たら読書モードを自動ON
- 読書モード中に妨げアプリへ遷移するとフルスクリーンで問いかけ表示
- 2/5/10分の寄り道タイマー + 終了時通知（1回のみ）
- 妨げアプリの選択、問いかけ頻度の設定

## 対象環境
- Android (minSdk 26)
- Kotlin / Android Studio
- 個人利用のみ

## セットアップ
### 1. SDK パス設定
`local.properties` に Android SDK のパスを設定します。

例:
```
sdk.dir=/Users/ryogaotake/Library/Android/sdk
```

### 2. ビルド
```
./gradlew assembleDebug
```

APK 出力先:
```
app/build/outputs/apk/debug/app-debug.apk
```

## 使い方
1. アプリを起動
2. 通知権限（Android 13+）を許可
3. 画面の「アクセシビリティ設定を開く」から
   「読書モード監視」を有効化
4. Kindleで読書開始

## 設定項目
- 妨げアプリの選択
- 問いかけ頻度
  - 毎回
  - 読書中最初の1回のみ
  - 10/30/60分に1回

## コンポーネント構成
- `AppMonitorAccessibilityService`
- `PromptActivity`
- `MainActivity`
- `DetourAlarmReceiver`
- `SettingsRepository`
- `KindleLauncher`

## ドキュメント
- ビルド手順: `document/build_guide.md`
- 実機テストチェックリスト: `document/device_test_checklist.md`
- 実機テスト手順: `document/device_test_steps.md`

## 注意事項
- 完全ブロックや強制ロックは行いません。
- アクセシビリティサービスの有効化が必須です。
- 通知を受け取るには通知権限の許可が必要です。

## 将来拡張（予定）
- 日次読書レポート
- 読書目標
- 他アプリの集中モード対応
