# サーバーへの導入とアイテム配布

[アイテム一覧](README.md)

1. リポジトリのビルド対象である Paper 1.21.11 と Java 21 を用意します。
2. リポジトリのルートで `./gradlew shadowJar` を実行します。Windows では `gradlew.bat shadowJar` を使います。
3. `build/libs/` に生成される分類子なしの `Electronics-0.1.0+1.21.11.jar` をサーバーの `plugins/` に入れて起動します。

## コマンドと権限

`/electronics` の別名は `/e9s` です。各コマンドには共通権限 `electronics.command` と、表にあるサブコマンド権限の両方が必要です。

| コマンド | サブコマンド権限 | 動作 |
| --- | --- | --- |
| `/e9s give <内部ID> [個数]` | `electronics.command.give` | 実行したプレイヤーのインベントリに追加。既定は1個 |
| `/e9s recipe [all]` | `electronics.command.recipe` | ゲーム内で追加アイテムのクラフトと注入レシピを閲覧。`all` を付けるとサーバーのほかのクラフトレシピも表示 |
| `/e9s getBlock <x> <y> <z>` | `electronics.command.getBlock` | 実行したプレイヤーのワールド内の指定座標で、読み込み済みのブロック情報を確認 |

たとえば `/e9s give generator_item 1` で発電機を自分に1個配布できます。別のプレイヤーへの配布はゲーム内でアイテムを手渡してください。実行前にインベントリに空きを確保してください。

## リソースパック

同梱の `resource-pack/` にはモデル、GUI、効果音と日本語・英語の翻訳があります。フォルダーの中身を ZIP にし、ZIP の直下に `pack.mcmeta` と `assets/` が来るようにします。

- クライアントで適用する場合は ZIP を Minecraft の `resourcepacks/` に置き、設定の「リソースパック」で有効にします。日本語表示には言語設定で「日本語」を選びます。
- サーバーで配布する場合は ZIP をクライアントが取得できる URL に置き、`server.properties` の `resource-pack` に URL、`resource-pack-sha1` に ZIP の SHA-1 を設定します。サーバーを起動し直し、接続時にクライアントでパックを適用します。
