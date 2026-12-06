# FabulousZPatPat

Аддон к PatPat с поцелуями и пятюней. Автор аддона — **ZixxyZz**. [Страница проекта](https://zixxyy.github.io/Landing/)

<img src="img/banner.webp" width="800px" alt="Banner"/>


# 💬 Description
Simple in-use client side Fabric mod for patting any (living) mobs! If you have ever wanted to pet your pet, this mod is for you!

<img src="img/showcase.webp" width="800px" alt="Showcase"/>

# 🔥 Custom Animations
You can create your OWN animations, and then upload them to Modrinth or CurseForge, because they can be created by using resource packs! Read [**Wiki**](https://github.com/LopyMine/PatPat/wiki/) for more information.

Below you can see some of the custom animations that were made during the DEV period :D

<img src="img/custom_animations.webp" width="800px" alt="Showcase"/>

# 🎮 Multiplayer Support
Also this mod supports multiplayer, just by adding this mod at the server you can patting together with friends!

<img src="img/multiplayer_showcase.webp" width="800px" alt="Showcase"/>

<img src="img/network_showcase.png" width="800px" alt="Showcase"/>

# ⚡ PatPat Plugin

If you have non-Fabric server, you can install PatPat Plugin on your Bukkit/Spigot/Paper server! This Plugin just provides the **server-side** functionality of the PatPat for non-Fabric Servers. 

For now, the PatPat Plugin should support most of the currently available server cores, such as Bukkit, Spigot, Paper and on other their forks. I recommend just to test it on your server.

**If you see that this plugin doesn't work at your server, please open issue about it at [**Github Issues**](https://github.com/LopyMine/PatPat-Plugin/issues) page.** Currently, in plans to add support for Velocity servers.

# 🇺🇳 Translation <a href="https://weblate.nik51.name/engage/patpat/"><img src="https://weblate.nik51.name/widget/patpat/patpat/svg-badge.svg" alt="Translation status" /></a>

You can help translate this mod via Weblate here: https://weblate.nik51.name/projects/patpat/

I sincerely thank all translators! Lead translators will be credited in Mod Menu for each language

# 📔 Open Source

All code of PatPat Mod and Plugin is open source. Anyone can read and verify it!

| PatPat | Link |
| ------- | ------- |
| Mod | [**Github**](https://github.com/LopyMine/PatPat) |
| Plugin | [**Github**](https://github.com/LopyMine/PatPat-Plugin) |

## ZPat · эмоции и громкость

| Бинд | Действие |
| --- | --- |
| Shift + ПКМ | Тихий патпат. Наведи прицел на моба или игрока и удерживай около 0,1 секунды. |
| Shift + Alt + ПКМ | Обычный патпат. |
| Ctrl + Shift + ПКМ | Дружеский хлопок. Оба игрока смотрят друг на друга, зажимают комбинацию почти одновременно и отпускают её, когда полоска зарядки становится зелёной. |
| Клавиша справа от L (`;` / `Ж`) | Поцелуй. Встань не дальше одного блока от другого игрока, наведи на него прицел и удерживай клавишу 3 секунды. Заряд видно по розовой полоске и движению пустой руки. В конце персонаж взмахивает рукой и звучит поцелуй. |

В настройках управления в категории PatPat можно переназначить обычный патпат, `Gentle pat`, `High five` и `Kiss`. Если `Gentle pat` или `High five` не назначены, используются комбинации из таблицы.

Для сетевых эмоций установи подходящий JAR и Fabric API на оба клиента. Есть отдельные сборки для Minecraft 1.21.11 и 26.1. ProxLib уже входит в JAR, серверная установка не нужна. Зайти на сервер можно и без мода. Если сервер или античит фильтрует сообщения ProxLib, сетевые эмоции могут не появиться. [Как работает ProxLib](https://modrinth.com/project/proxlib)

Команды `/zpat practice` и `/zpat preview` требуют прав оператора уровня 2. В одиночном мире для них включи команды в настройках мира. Для тренировки введи `/zpat practice clap`, затем с пустой рукой держи **Ctrl + Shift + ПКМ** и отпускай комбинацию у конца зарядки в 2,2 секунды. Напарник попадает точно в цель, а игра показывает полученный тир и твоё отклонение в миллисекундах. Режим действует до выхода из мира или команды `/zpat practice off`.

Для предпросмотра обоих звуков поцелуя используй `/zpat preview kiss send 1` и `/zpat preview kiss send 2` со стороны отправителя. Замени `send` на `receive`, чтобы увидеть след и услышать тот же звук со стороны получателя. `/zpat preview clap 1` — `/zpat preview clap 4` показывают картинку и проигрывают звук выбранного тира. Ранний отпуск после начала зарядки даёт тир 1, если тайминг не попадает в окно более высокого тира. Тир 4 срабатывает, если оба отпустили кнопки в пределах 220 мс от конца зарядки и разница между их результатами не превышает 220 мс.

Громкость задаётся отдельно на каждом клиенте и сохраняется между запусками. Диапазон от 0 до 100, где 0 выключает звук эмоции. Например, `/zpat all 70` меняет все четыре настройки, а `/zpat safe 25` меняет только тихий патпат. Остальные команды — `/zpat pat 100`, `/zpat kiss 60` и `/zpat clap 80`.

Обычный патпат (Shift + Alt + ПКМ) виден игрокам со стандартным PatPat. Если на сервере есть PatPat или его плагин, поглаживания идут через сервер. В остальных случаях игроку со стандартным PatPat нужен включённый ProxLib для этого сервера.

### Свои звуки и след поцелуя

Пути ниже считаются от [папки ресурсов мода](src/main/resources/assets/patpat). Можно править исходники и пересобрать мод или повторить структуру `assets/patpat/` внутри ресурспака.

- След поцелуя лежит в `textures/emotes/kiss/mark.png`. Каждый след появляется у получателя в случайном месте и под случайным углом. Несколько следов видны одновременно, и каждый держится 8,5 секунды. Чат, инвентарь и меню паузы отображаются под следами.
- В `sounds/kiss/` лежат два OGG, из которых Minecraft случайно выбирает один при воспроизведении события `kiss/kiss`. Чтобы добавить свой, положи файл рядом и допиши его путь в массив `sounds` в [sounds.json](src/main/resources/assets/patpat/sounds.json).
- Картинки хлопка лежат в `textures/emotes/clap/1.png` — `4.png`, звуки в `sounds/clap/1.ogg` — `4.ogg`. Тир задаёт номер файла. Картинка держится в центре экрана около 1,5 секунды. В ресурспаке добавь `"replace": true` к событию, если хочешь полностью заменить стандартный звук.
- Для обычного патпата добавь OGG, например `sounds/pat/extra.ogg`, и допиши `"patpat:pat/extra"` в массив события `patpat`. Minecraft будет выбирать этот звук вместе с исходными.

Логика тихого патпата, поцелуя и хлопка находится в отдельных папках [emote/safe](src/main/java/net/lopymine/patpat/emote/safe), [emote/kiss](src/main/java/net/lopymine/patpat/emote/kiss) и [emote/clap](src/main/java/net/lopymine/patpat/emote/clap). Пороги качества и длительность зарядки можно менять в [ClapTiming.java](src/main/java/net/lopymine/patpat/emote/clap/ClapTiming.java).
