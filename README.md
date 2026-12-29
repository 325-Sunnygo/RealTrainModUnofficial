<div align="center">

# RealTrainModUnofficial

**RealTrainMod (RTM) を Minecraft 1.21.1 で。非公式移植版**

[![Release](https://img.shields.io/github/v/release/325-Sunnygo/RealTrainModUnofficial?style=for-the-badge&label=Download&color=2EA44F)](https://github.com/325-Sunnygo/RealTrainModUnofficial/releases/latest)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=for-the-badge)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1+-E07A2E?style=for-the-badge)
![Fabric](https://img.shields.io/badge/Fabric-対応-C6A97A?style=for-the-badge)
[![Discord](https://img.shields.io/badge/Discord-参加する-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.com/invite/q26nghFS3H)

[ダウンロード](https://github.com/325-Sunnygo/RealTrainModUnofficial/releases/latest) ・
[導入方法](#導入方法) ・
[追加 mod](#追加-mod) ・
[不具合の報告](#不具合の報告)

</div>

---

RTMU は、鉄道 mod **RealTrainMod** と、その改良版 **KaizPatchX** を Minecraft 1.21.1 向けに作り直した mod です。
本家と同じ挙動のまま、軽く動くことを目指しています。

配布を許可してくださった皆さまに、心より感謝いたします。

> [!NOTE]
> このmodは Claude Code、Codex を使用して制作しています。

## 特徴

- **列車とレール** — マーカーで線路を敷き、列車を連結して運転できます。分岐、カント、勾配にも対応
- **鉄道設備** — 信号機、踏切、架線、改札機、券売機、転轍機、列車検知器、スピーカーなど
- **モデルパック対応** — 1.7.10 / 1.12.2 向けの RTM モデルパックを読み込めます
- **スクリプト対応** — 本家と同じ Nashorn を同梱。別途の導入は不要です
- **NeoForge / Fabric 両対応** — どちらも同じ内容です
- **軽量化** — 描画とスクリプトの処理を作り直し、無駄な処理を減らしました
- **AppleExtended のアイテム** — 一部の独自アイテムを収録

## 導入方法

1. **1.21.1 用**の [NeoForge](https://neoforged.net/) か [Fabric](https://fabricmc.net/) を導入します。
2. [最新版](https://github.com/325-Sunnygo/RealTrainModUnofficial/releases/latest)から、使うローダーに合う `.jar` をダウンロードします。
3. **解凍せずに** `mods` フォルダへ入れます。

| ローダー | ファイル | ほかに必要なもの |
| :--- | :--- | :--- |
| NeoForge | `realtrainmodunofficial-neoforge-x.x.x.jar` | なし |
| Fabric | `realtrainmodunofficial-fabric-x.x.x.jar` | [Fabric API](https://modrinth.com/mod/fabric-api) |

### モデルパックの追加

モデルパックの `.zip` も、解凍せずに `mods` フォルダへ入れてください。

> [!NOTE]
> ほかの mod の機能を使うパックは、その mod がないと動かないことがあります。

## 追加 mod

必要なものだけ、RTMU と同じ `mods` フォルダへ入れてください。どれも NeoForge 版と Fabric 版があります。

| mod | 内容 |
| :--- | :--- |
| [SignalControllerMod](https://github.com/325-Sunnygo/RTMU-SignalControllerMod_1.21.1) | 閉塞信号を自動で制御 |
| [ATSAssistMod](https://github.com/325-Sunnygo/RTMU-ATSAssistMod_1.21.1) | 地上子と保安装置 (ATC / TASC / ATO / ATS-Ps など) |
| [WebCTC](https://github.com/325-Sunnygo/RTMU-WebCTC_1.21.1) | ブラウザから列車や信号の状態を確認・操作 |

> [!IMPORTANT]
> SignalControllerMod は、以前は RTMU に内蔵されていました。**1.1.0 からは別の mod** です。
> 使っているワールドでは、更新のときに一緒に入れてください。

## 不具合の報告

不具合やご要望は [Discord サーバー](https://discord.com/invite/q26nghFS3H)へお願いします。次の情報があると調べやすくなります。

- RTMU のバージョンと、使っているローダー (NeoForge / Fabric)
- 一緒に入れている mod とモデルパック
- 起きたことと、その手順
- クラッシュした場合は**クラッシュログ** (`crash-reports` フォルダ)

> [!IMPORTANT]
> クラッシュログがない場合、対応いたしかねます。

<details>
<summary><b>開発者向け: ビルド方法</b></summary>

Java 21 が必要です。

```sh
git clone https://github.com/325-Sunnygo/RealTrainModUnofficial.git
cd RealTrainModUnofficial
./gradlew assemble              # NeoForge 版
cd fabric && ./gradlew assemble  # Fabric 版
```

| | NeoForge | Fabric |
| :--- | :--- | :--- |
| RTMU 本体 | `build/libs` | `fabric/build/libs` |
| 追加 mod | `(mod)/build/libs` | `(mod)/fabric/build/libs` |

`(mod)` は `signalcontroller` / `atsa` / `webctc` です。
ソースは両方で共用し、Fabric だけの部分は `fabric` フォルダにあります。

</details>

## クレジット

| プロジェクト | 作者 |
| :--- | :--- |
| **RealTrainMod / NGTLib** | `ngt5479` |
| **KaizPatchX** | `(c) Kaiz_JP and other authors 2021` |
| **AppleExtended / fixRTM** | `(c) Applepie and other authors 2026` / `(c) anatawa12 and other authors 2020` |
| **SignalControllerMod** | `masa300` |
| **E257系パック** | `fuyuzero` |
| **Nashorn** | `OpenJDK Nashorn contributors` |

1.21.1 への移植: [325-Sunnygo](https://github.com/325-Sunnygo)

## ライセンス

GNU LGPLv3 (追加条項あり)。詳しくは [LICENSE](LICENSE) をご覧ください。

RTMU は非公式の移植版です。本家の作者さまへの RTMU に関するお問い合わせはお控えください。
