# プライバシーポリシー — BeadCheck

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先:** maanindersinghsidhu@gmail.com

## 1. オフラインファーストアーキテクチャ

BeadCheckのコアとなる溶接パラメータマトリクス、インタラクティブなビード断面ビジュアライザ、欠陥ガイド、ローカルレシピ保存は、アカウントやインターネット接続を必要とせず、デバイス上で100%オフラインで動作します。

## 2. カメラと写真へのアクセス

- `android.permission.CAMERA` およびギャラリーの写真選択は、Pro版AIビード診断のために溶接ビードの写真撮影または選択を行う場合にのみ使用されます。
- ライブのGemini 2.5 Flash診断 (Pro) を使用する場合、選択された溶接写真とアクティブな溶接パラメータは、診断結果を生成する目的でのみFirebase AI Logicに安全に送信され、広告目的での販売や利用はされません。

## 3. 任意のアカウントとクラウド同期

- Googleでのサインイン (Android Credential Manager および Firebase Authentication経由) は完全に任意です。
- サインインして機材同期を有効にすると、溶接機プロファイル、溶接レシピ、ビード監査がマルチデバイスバックアップ専用として、Cloud Firestore内の隔離されたユーザーパス (`fleet-04-maani` / `bead-check`) に保存されます。

## 4. サブスクリプションと決済

アプリ内購入 (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) は Google Play Billing によって処理されます。Northfield Software LTD は決済カード番号を収集または保存しません。

## 5. データ削除とリクエスト

アプリ内でいつでもサインアウトや保存済みレシピ・機材の削除を行うことができます。また、クラウド同期されたレコードの削除をリクエストするには `maanindersinghsidhu@gmail.com` までメールをお送りください。
