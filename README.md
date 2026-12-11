# ゆきまち開拓記(試作)

## 公開とログインの設定
1. このリポジトリを Public にする(無料プランで GitHub Pages を使う場合)。
2. リポジトリの Settings → Pages で、main ブランチを公開する。表示されたURLを控える。
3. Supabaseでプロジェクトを作り、SQL Editorで `supabase.sql` を実行する。
4. Supabaseの Authentication → Providers(Sign In / Providers)で GitHub を開き、表示される Callback URL を控える。
5. GitHubの Settings → Developer settings → OAuth Apps で新規作成する。
   - Homepage URL: 手順2のURL
   - Authorization callback URL: 手順4のURL
6. 発行された Client ID と Client Secret を、SupabaseのGitHub設定に入れて有効化する。
7. Supabaseの Authentication → URL Configuration で、Site URL と Redirect URLs に手順2のURLを登録する。
8. `index.html` の先頭にある `SUPABASE_URL` と `SUPABASE_ANON_KEY`(anon または publishable キー)を入れて、再アップロードする。

Client Secret と service_role / secret キーは、リポジトリに置かないこと。

## 注意
セーブデータはブラウザ側で作るため、本人による改ざんは防げない。ランキングや課金を入れる前に、サーバー側の検証が必要。

## メールアドレスでのログイン
Supabaseの Authentication → Sign In / Providers で Email を有効にし、「Confirm email」をオフにする。
オンのまま公開する場合は、独自のSMTP設定が必要(標準のメール送信は制限が厳しい)。


## クレジット
- 描き下ろしアイコン: `assets/icons/`(画面・遺物・素材・地図。制作者がChatGPTで作成)
- その他のアイコン: [game-icons.net](https://game-icons.net) (Lorc, Delapouite ほか / CC BY 3.0)
- UIの枠・ボタン・地図: [Kenney UI Pack - Adventure](https://kenney.nl/assets/ui-pack-adventure) (CC0)
- フォント: DotGothic16 (SIL OFL)

- 建物・やぐらの3Dモデル: [Quaternius](https://quaternius.com) Ultimate Fantasy RTS (CC0)

- 効果音 (CC0): lavender.pet のCC0効果音集「100 CC0 wood/metal SFX」「80 CC0 RPG SFX」「100 CC0 SFX 2」「75 CC0 breaking/falling/hit SFX」(斧・木材・修理・柵・打撃・コイン・扉・ページ・ボタン・足音・矢)
- BGM (OpenGameArt / CC0): "Snow Stage"・"8bit Action Final Boss Battle" by MintoDog, "land of snow" by haruta, "Happy Town" by Guy G. Gamerson, "Snow Theme" by Cleyton Kauffman
- ジングル (CC0): Beatscribe「Homebrew VGM」, Kenney「Music Jingles」
- 狼の声 (CC0): lavender.pet「80 CC0 creature SFX」(barking・hurt・howl)、「beast_or_animal」(Growl)
- ジングル(開始・レベルアップ・建築・遺物・宝・夜明け・夜・町の完成・警告・ゲームオーバー・エンディング・レアイベント): このゲーム用にプログラムで合成したオリジナル音(assets/sfx/j_*.mp3)
- 環境音 (CC0): garsipal「Red Eclipse ambience」(eerie_wind・fire_loop)
- 音源の入手元: [free-sfx-library](https://github.com/Robj1925/free-sfx-library)(各音源のライセンス記載を確認済み)

## Android 版 (APK)
- ダウンロード: https://github.com/kanzakiaten/yukimachi/releases/download/apk-latest/yukimachi.apk
- `android/` の中身を GitHub Actions(`.github/workflows/apk.yml`)がビルドし、リリース「apk-latest」に置きます。`android/` を変更して main に push すると作り直されます。
- アプリは公開中のゲーム(GitHub Pages)を全画面で開くだけなので、ゲームの更新はアプリを入れ直さなくても反映されます。遊ぶにはネット接続が必要です。
- 署名の鍵 `android/app/yukimachi.keystore` はリポジトリに入っています(誰でも同じ鍵で署名できる状態)。ストアに出す場合は鍵を作り直し、GitHub の Secrets に移してください。
