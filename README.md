# Unloaded

Horror ARG мод для Minecraft **1.21.1** на **NeoForge**.

На краю прогруженных чанков что-то есть. Названия сущностей нигде в игре не показываются, только в файлах.

[![Build](../../actions/workflows/build.yml/badge.svg)](../../actions/workflows/build.yml)

## Сущности

| Файл | Поведение |
|------|-----------|
| `unloaded:0x00` | Появляется на самом дальнем кольце прогруженных чанков, звучит пещерный гул. Стоит 10 секунд, исчезает, если подойти. |
| `unloaded:e0jar` | Появляется далеко и стоит, глядя на игрока. Когда игрок посмотрел на него (с прямой видимостью), бежит к игроку с зацикленным звуком. Исчезает, подбежав близко. |

Одновременно у игрока активна только одна сущность. Появляются раз в случайное время (по умолчанию 3-15 минут).

## Установка

1. Нужен NeoForge 1.21.1.
2. Скачай jar из [Releases](../../releases) (или из Actions -> Artifacts) и положи в `mods/`.

## Конфиг

`config/unloaded-common.toml`. Для теста: `minDelaySeconds = 5`, `maxDelaySeconds = 5`, `e0jarChancePercent = 100`.
Там же время жизни, дистанции, угол «заметил», скорость e0jar, ограничение «только Overworld».

## Сборка

Нужен JDK 21.

```
./gradlew build      # jar в build/libs/
./gradlew runClient  # запуск клиента для теста
```

Релиз: поставь тег `v0.1.0` и запушь, GitHub Actions соберёт jar и приложит к Release.

## Ресурсы

- `assets/unloaded/sounds/deep_cave.ogg`, `e0jar_chase.ogg` (mono, чтобы звук был позиционным)
- `assets/unloaded/textures/entity/0x00.png`, `e0jar.png` (скины 64x64)
