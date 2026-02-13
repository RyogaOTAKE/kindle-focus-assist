# MVP: Kindle読書支援アプリ

## 目的
Kindleでの読書中にSNSやYouTubeなどへ無意識に移動してしまう行動を、強制せず優しく気づきに変えるための個人用Androidアプリです。

## 基本コンセプト
- 制限や禁止ではなく「問いかけ」
- 罪悪感を与えない
- 読書という望ましい行為を守る
- 依存ではなく関係性を扱う

---

## 対象環境
- Android
- Kotlin
- Android Studio
- Codex Web での実装
- 個人利用のみ (Google Play配布なし)

---

## 解決したい課題
- Kindle読書中にChrome / Gmail / YouTube / ゲームへ寄り道してしまう
- SNSや動画を反射的に開いてしまう
- 集中が途切れやすい

---

## MVP仕様

### 読書モード
- Kindleアプリ(com.amazon.kindle)が前面に来たら自動ON
- Kindleから離れて30秒戻らなければ自動OFF

### 妨げアプリ
- Chrome
- Gmail
- YouTube
- その他ゲームアプリ(ユーザー選択)

### 問いかけ挙動
- 読書モード中に妨げアプリへ入った瞬間に必ず表示
- 表示はフルスクリーンActivity
- 強制ブロックはしない

### 問いかけ内容
- 2分だけ寄り道
- 5分だけ寄り道
- 10分だけ寄り道
- 読書に戻る(Kindle起動)
- このアプリは妨げではない

### 寄り道終了
- タイマー終了時に1回だけ通知
- Kindleを開く / あと2分

---

## 設定項目
- 妨げアプリの選択
- 問いかけ頻度
  - 毎回
  - 読書中最初の1回のみ
  - 10分/30分/60分に1回

---

## 状態管理

- readingMode: Boolean
- lastSeenKindleAt: Long
- detourUntil: Long
- detourPackage: String?
- lastPromptAt: Long
- promptedOnceInSession: Boolean
- blockedPackages: Set<String>

---

## 技術設計

### 前面アプリ検知
AccessibilityServiceでTYPE_WINDOW_STATE_CHANGEDイベントを監視

### タイマー
AlarmManager + BroadcastReceiver

### UI
- PromptActivity: Compose
- MainActivity: 設定UI

### データ保存
DataStore(Preferences)

---

## コンポーネント構成

- AppMonitorAccessibilityService
- PromptActivity
- MainActivity
- DetourAlarmReceiver
- SettingsRepository
- KindleLauncher

---

## UX原則
- 責めない
- 赤い警告を使わない
- 通知は最小限
- 行動の余白を残す

---

## MVPでやらないこと
- 完全ブロック
- 強制ロック
- 音の制御
- 詳細な統計やランキング

---

## 将来拡張
- 日次読書レポート
- 読書目標
- 他アプリの集中モード対応
