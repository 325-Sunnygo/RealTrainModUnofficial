# RealTrainModUnofficial

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62b47a)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1%EF%BD%9E-e07a2e)](https://neoforged.net/)
[![Fabric](https://img.shields.io/badge/Fabric-0.16.14%EF%BD%9E-c6a97a)](https://fabricmc.net/)
[![Release](https://img.shields.io/github/v/release/325-Sunnygo/RealTrainModUnofficial?label=Release&color=2ea44f)](https://github.com/325-Sunnygo/RealTrainModUnofficial/releases/latest)
[![Discord](https://img.shields.io/badge/Discord-Join-5865f2?logo=discord&logoColor=white)](https://discord.com/invite/q26nghFS3H)

## 概要 / About

鉄道mod **RealTrainMod (RTM)** と、その改良版 **KaizPatchX** を Minecraft 1.21.1 向けに作り直した非公式の移植版です。<br>
本家と同じ挙動のまま、軽く動くことを目指しています。NeoForge と Fabric の両方に対応しています。<br>
<br>
An unofficial port of the railway mod **RealTrainMod (RTM)** and its improved version **KaizPatchX**, rebuilt for Minecraft 1.21.1.<br>
It aims to behave the same as the original while running light. Both NeoForge and Fabric are supported.<br>
<br>
配布を許可してくださった皆さまに、心より感謝いたします。<br>
<br>
このmodは Claude Code、Codex を使用して制作しています。<br>
This mod was made using Claude Code and Codex.

## 注意事項 / Notice

導入や更新の前に、**必ずワールドデータのバックアップを取ってください**。<br>
このmodの使用によって生じた損害や損失について、作者は一切責任を負いません。<br>
<br>
**Make sure to back up your world data** before installing or updating this mod.<br>
The author is not responsible for any damage or loss caused by using this mod.

RTMUは非公式の移植版です。本家の作者さまへのRTMUに関するお問い合わせはお控えください。<br>
This is an unofficial port. Please do not contact the original authors about RTMU.

## ダウンロード / Download

- [最新リリース / Latest Release](https://github.com/325-Sunnygo/RealTrainModUnofficial/releases/latest)

## 機能 / Features

### ● レール

マーカーを置いて線路を敷きます。分岐、カント、勾配に対応しています<br>
Lay tracks by placing markers. Switches, cant and slopes are supported.

### ● 列車

電車、気動車、貨物列車、タンク車を設置して運転します<br>
Place and drive electric trains, diesel trains, freight cars and tankers.

連結するには、バールかレンチを持ってつなぎたい側の台車を右クリックし、連結モードにします。もう一度右クリックすると自動で連結しに行きます。
連結済みの台車をバールで右クリックすると切り離します。

### ● 鉄道設備

信号機、踏切、架線、碍子、改札機、券売機、転轍機、列車検知器、車止め、スピーカーなどを設置します<br>
Place signals, crossing gates, wires, insulators, ticket gates, ticket vendors, point machines, train detectors, bumping posts, speakers and more.

### ● モデルパック

1.7.10 / 1.12.2向けのRTMモデルパックを読み込みます<br>
Loads RTM model packs made for 1.7.10 and 1.12.2.

ほかのmodの機能を使うパックは、そのmodがないと動かないことがあります。

### ● スクリプト

本家と同じNashornを内蔵しています。別途の導入は不要です<br>
Nashorn, the same script engine as the original, is built in. No extra install is needed.

### ● AppleExtendedのアイテム

車両ブロックやフォーメーションメーカーなど、一部の独自アイテムを収録しています<br>
Includes some of the original items from AppleExtended, such as the Train Model Block and FormationMaker.

## 追加mod / Add-ons

各追加MODの共通JARはFabricとNeoForgeの両方に対応しています。使いたい追加MODのJARだけを、RTMU本体と同じ `mods` フォルダに入れてください。<br>
Each add-on has its own universal JAR for Fabric and NeoForge. Place the JARs for the add-ons you want in the same `mods` folder as RTMU.

- [SignalControllerMod](https://github.com/325-Sunnygo/RTMU-SignalControllerMod_1.21.1) : 閉塞信号を自動で制御 / Automatic block signal control
- [ATSAssistMod](https://github.com/325-Sunnygo/RTMU-ATSAssistMod_1.21.1) : 地上子と保安装置 / Ground units and train protection systems
- [WebCTC](https://github.com/325-Sunnygo/RTMU-WebCTC_1.21.1) : ブラウザから列車や信号を確認・操作 / Monitor and control trains and signals from a browser
- [Worldconverter](https://github.com/325-Sunnygo/RTMU-Worldconverter_1.21.1) : 旧RTMワールドの変換 / Convert legacy RTM worlds

SignalControllerModは、1.1.0から別のmodになりました。以前のRTMUで使っていたワールドでは、更新のときに一緒に入れてください。<br>
SignalControllerMod has been a separate mod since 1.1.0. If your world used it in an older RTMU, install it together when you update.

## 導入方法 / How to install

1.21.1用の [NeoForge](https://neoforged.net/) か [Fabric](https://fabricmc.net/) を導入し、共通版の `.jar` を **解凍せずに** `mods` フォルダに入れます。<br>
Install NeoForge or Fabric for 1.21.1, then put the universal `.jar` into the `mods` folder without extracting it.

- NeoForge / Fabric 共通版 / Universal : `realtrainmodunofficial-universal-x.x.x.jar`（Fabric ※1）

モデルパックの `.zip` も、解凍せずに `mods` フォルダに入れてください。<br>
Model pack `.zip` files also go into the `mods` folder without being extracted.

※1:[Fabric API](https://modrinth.com/mod/fabric-api) も必要です。<br>
[Fabric API](https://modrinth.com/mod/fabric-api) is also required.

## 不具合の報告 / Bug reports

[Discordサーバー](https://discord.com/invite/q26nghFS3H)へお願いします。次の情報を添えてください。<br>
Please report on the [Discord server](https://discord.com/invite/q26nghFS3H) with the following information.

- RTMUのバージョンとローダー / RTMU version and loader
- 一緒に入れているmodとモデルパック / Other mods and model packs installed
- 起きたことと、その手順 / What happened and how to reproduce it
- クラッシュした場合は `crash-reports` フォルダのログ / The log in `crash-reports` if the game crashed

クラッシュログがない場合、対応いたしかねます。<br>
Crashes cannot be investigated without a crash log.

## 開発 / Development

Java 21が必要です。NeoForge版と共通のソースは `neoforge/src/` にあり、Fabric専用のコードとリソースは `fabric/src/` にあります。<br>
Java 21 is required. NeoForge and shared sources are in `neoforge/src/`. Fabric-specific code and resources are in `fabric/src/`.

```sh
git clone https://github.com/325-Sunnygo/RealTrainModUnofficial.git
cd RealTrainModUnofficial
./gradlew universalJar
```

各ローダーの設定は `gradle/neoforge/` と `gradle/fabric/` にあります。個別のGradleタスクには `-p` で対象フォルダを指定します。<br>
The loader builds live in `gradle/neoforge/` and `gradle/fabric/`. Use `-p` with the corresponding directory for loader-specific tasks.

`universalJar`、`assemble`、`build` は本体と配置済みの追加MODをそれぞれ1本の共通JARとして `dist/` に出力します。追加MODごとのタスクは `atsaUniversalJar`、`signalcontrollerUniversalJar`、`webctcUniversalJar`、`worldconverterUniversalJar` です。<br>
The `universalJar`, `assemble` and `build` tasks write one universal JAR per mod to `dist/`. Use `atsaUniversalJar`, `signalcontrollerUniversalJar`, `webctcUniversalJar` or `worldconverterUniversalJar` to package a specific add-on.

追加MODは `addons/atsa/`、`addons/signalcontroller/`、`addons/webctc/`、`addons/worldconverter/` に配置します。各MODのソースは `neoforge/src/` と `fabric/src/`、ビルド設定は `gradle/neoforge/` と `gradle/fabric/` にあります。<br>
Place the add-ons in `addons/atsa/`, `addons/signalcontroller/`, `addons/webctc/` and `addons/worldconverter/`. Each uses `neoforge/src/` and `fabric/src/` for sources, with build settings in `gradle/neoforge/` and `gradle/fabric/`.

## クレジット / Credits

- RealTrainMod / NGTLib : ngt5479
- KaizPatchX : (c) Kaiz_JP and other authors 2021
- AppleExtended : (c) Applepie and other authors 2026
- fixRTM : (c) anatawa12 and other authors 2020
- SignalControllerMod : masa300
- E257系パック / E257 pack : fuyuzero
- Nashorn : OpenJDK Nashorn contributors
- 1.21.1への移植 / Port to 1.21.1 : [325-Sunnygo](https://github.com/325-Sunnygo)

## License

GNU LGPLv3 (追加条項あり / with additional terms). See [LICENSE](LICENSE) for details.
