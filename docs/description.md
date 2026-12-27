![Hookahs - six hookah tiers, a lit diamond hookah and a sunset over the water](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/hookahs-1.0.6.png)

[Download Hookahs 1.0.6](https://github.com/MASHINKA34/Hookah-Mod/releases/tag/v1.0.6) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hookahs) · [Modrinth](https://modrinth.com/mod/hookahs) · [На русском](#hookahs-ru)

Craftable hookahs for Minecraft. Set one up, fill it with tobacco, charcoal and water, and smoke it with your friends.
Sixteen tobacco blends give you buffs, turn your exhale into a combat cone or send you on a trip,
and an intoxication meter keeps track of how much you have smoked.

![Getting started](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_en_getting_started.png)

1. Craft a bowl, a shaft and a flask, combine them into a hookah and place it.
2. Open the hookah and attach a hose: short (5 blocks) or long (10 blocks).
3. Add tobacco, Hookah Charcoal and a Hookah Water Bottle.
4. With a mouthpiece in your inventory, press **Take** in the menu. Then hold right-click with the mouthpiece in hand to draw and release to exhale.

A longer draw makes a bigger cloud. Tobacco and charcoal last 20 puffs, water lasts 200.
One hose serves one player at a time.

The **Hookah Guide** (a book plus tobacco) explains everything in game.
With JEI installed, every recipe is shown there.

![Features](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_en_features.png)

- **Hookah tiers** - normal, leather, gold, iron and diamond. A sixth tier, netherite, is available in Minecraft 1.16 and later. Upgrades preserve the contents.
- **Wear your hookah** - shift-right-click a placed hookah with an empty hand to put it in your chest slot.
  It gives armor by tier, **Z** opens its menu, and other players can connect to it.
  Shift-right-click a block with both hands empty to put it back down.
- **Useful blends** - each puff adds to the effect time instead of resetting it:
  - Apple - Regeneration
  - Honey - Saturation
  - Citrus - Haste
  - Coffee - Speed and Haste
  - Mint - Speed
  - Lavender - Night Vision
  - Miner's - Night Vision and Haste
  - Traveler's - Speed II
  - Fisher's - Sea Luck II, a new effect that helps with fishing
- **Combat blends** - poison, fire and ice smoke hit enemies in front of you, healing smoke restores nearby players.
  Fire can set things alight and ice can freeze water. Both respect claims, PvP rules and adventure mode,
  and can be limited or turned off in the server config.
- **Special blends** - Abyss (visions in the world), Hashish (a spiral screen effect with music)
  and Pal Palych (a full-screen video trip).
- **Intoxication** - Sober, Relaxed (Regeneration), High (Slowness), Trip (Nausea and trip visuals)
  and Overdose (Nausea, Weakness, Hunger and short blindness). The **Tonometer** shows your level, and it goes down over time.
- **Smoke** - exhaled smoke takes the color of the blend, lingers, drifts and fills closed rooms.
  Everyone nearby hears the hookah bubbling.
- **Crops** - tobacco, mint and lavender. Their seeds drop from grass.
- **Extras** - White Monster and Sweet Water drinks from the brewing stand, and chickens that sometimes leave Chicken Poop.

![Compatibility](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_en_compatibility.png)

- **Installation** - Choose [one JAR for your Minecraft version and loader](../README.md#downloads-for-hookahs-106). Install it and the required libraries on both the client and the server.
- **Forge and Fabric** - 1.21.1, 1.20.1, 1.19.2, 1.18.2, 1.18.1, 1.18, 1.16.5, 1.16.4, 1.16.3, 1.15.2, 1.14.4.
- **Forge** also supports 1.12.2. **NeoForge** supports 1.21.1.
- **GeckoLib** is required on NeoForge, on Forge from 1.15.2 and on Fabric from 1.16.3.
- **Fabric** always requires Fabric API. From 1.16.3, install Forge Config API Port as well.
- **Optional integrations** depend on the game version and loader.
  - JEI - shows all recipes.
  - Create - filling, emptying and mixing recipes for Sweet Water and White Monster.
  - Croptopia - citrus and coffee blends use its fruit and coffee beans.

![Configuration](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_en_configuration.png)

- `hookahmod-server.toml` - server settings synced to players, including hose reach, puff timing, consumption,
  intoxication bands, combat smoke and room smoke.
- `hookahmod-client.toml` - per player: trip visuals.
- On Fabric 1.14.4 and 1.15.2, both files are in `config/`. Forge 1.12.2 uses `config/hookahmod-server.cfg` and `config/hookahmod-client.cfg`.

![Photosensitivity warning](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_en_photosensitivity.png)

Trips include flashing images, a jump scare, a full-screen video, a spiral shader and camera sway.
You can turn off individual effects or disable all of them using the `enabled` setting under `trips` in the client config.

![Notes](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_en_notes.png)

- Some of the textures were made with the help of AI image tools.
- Bugs and suggestions: [GitHub Issues](https://github.com/MASHINKA34/Hookah-Mod/issues)

---

# Hookahs (RU)

[Скачать Hookahs 1.0.6 для своей версии Minecraft](../README.md#downloads-for-hookahs-106)

Кальяны, которые можно скрафтить. Поставь кальян, заправь его табаком, углём и водой и кури вместе с друзьями.
Шестнадцать табаков дают бафы, превращают выдох в боевой конус или отправляют в трип,
а шкала накуренности следит за тем, сколько ты выкурил.

![С чего начать](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_ru_getting_started.png)

1. Скрафти чашу, шахту и колбу, собери из них кальян и поставь его.
2. Открой кальян и поставь шланг: короткий (5 блоков) или длинный (10 блоков).
3. Положи табак, кальянный уголь и воду для кальяна.
4. С мундштуком в инвентаре нажми **Взять** в меню. Затем держи ПКМ с мундштуком в руке, чтобы затянуться, и отпусти, чтобы выдохнуть.

Чем дольше затяжка, тем больше облако. Табака и угля хватает на 20 затяжек, воды - на 200.
Один шланг - один игрок.

**Руководство по кальяну** (книга и табак) рассказывает обо всём прямо в игре.
Если установлен JEI, все рецепты видны в нём.

![Возможности](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_ru_features.png)

- **Уровни кальяна** - обычный, кожаный, золотой, железный и алмазный. Начиная с Minecraft 1.16 доступен шестой уровень - незеритовый. При улучшении всё содержимое сохраняется.
- **Кальян на спине** - Shift+ПКМ пустой рукой по поставленному кальяну надевает его в слот нагрудника.
  Он даёт броню по уровню, **Z** открывает его меню, к нему могут подключаться другие игроки.
  Shift+ПКМ по блоку с пустыми руками ставит его обратно.
- **Полезные табаки** - каждая затяжка добавляет время эффекта, а не сбрасывает его:
  - Яблочный - Регенерация
  - Медовый - Насыщение
  - Цитрусовый - Спешка
  - Кофейный - Скорость и Спешка
  - Мятный - Скорость
  - Лавандовый - Ночное зрение
  - Шахтёрский - Ночное зрение и Спешка
  - Табак путешественника - Скорость II
  - Рыбацкий - Удача моря II, новый эффект для рыбалки
- **Боевые табаки** - ядовитый, огненный и ледяной дым бьют врагов перед тобой, лечебный лечит игроков рядом.
  Огонь может поджигать, лёд - замораживать воду. Оба учитывают приваты, правила PvP и режим приключения,
  их можно ограничить или выключить в серверном конфиге.
- **Особые табаки** - Табак Бездны (видения в мире), Табак с гашишем (спиральный эффект на экране с музыкой)
  и Пал Палыч (полноэкранный видео-трип).
- **Накуренность** - Трезв, Расслаблен (Регенерация), Накурен (Замедление), Трип (Тошнота и визуальные эффекты)
  и Передоз (Тошнота, Слабость, Голод и короткая слепота). **Тонометр** показывает уровень, со временем он снижается.
- **Дым** - выдох окрашивается в цвет табака, висит в воздухе, дрейфует и заполняет закрытые комнаты.
  Бульканье кальяна слышат все рядом.
- **Растения** - табак, мята и лаванда. Семена выпадают из травы.
- **Разное** - напитки Белый Монстр и Сладкая вода из варочной стойки и куры, которые иногда оставляют Куриный помёт.

![Совместимость](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_ru_compatibility.png)

- **Установка** - Выбери один JAR под свою версию Minecraft и загрузчик. Установи его и нужные библиотеки на клиент и сервер.
- **Forge и Fabric** - 1.21.1, 1.20.1, 1.19.2, 1.18.2, 1.18.1, 1.18, 1.16.5, 1.16.4, 1.16.3, 1.15.2, 1.14.4.
- **Forge** также поддерживает 1.12.2. Для **NeoForge** есть сборка на 1.21.1.
- **GeckoLib** нужна на NeoForge, на Forge с 1.15.2 и на Fabric с 1.16.3.
- **Fabric** всегда требует Fabric API. Начиная с 1.16.3 также установи Forge Config API Port.
- **Дополнительные интеграции** зависят от версии игры и загрузчика.
  - JEI - показывает все рецепты.
  - Create - рецепты наполнения, опустошения и смешивания для Сладкой воды и Белого Монстра.
  - Croptopia - цитрусовый и кофейный табаки делаются из её фруктов и кофейных зёрен.

![Настройки](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_ru_configuration.png)

- `hookahmod-server.toml` - настройки сервера, которые передаются игрокам. Здесь задаются длина шлангов, темп затяжек, расход,
  пороги накуренности, боевой дым и дым в комнатах.
- `hookahmod-client.toml` - у каждого игрока свой: визуальные эффекты трипов.
- На Fabric 1.14.4 и 1.15.2 оба файла лежат в `config/`. На Forge 1.12.2 используются `config/hookahmod-server.cfg` и `config/hookahmod-client.cfg`.

![Предупреждение о вспышках](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_ru_photosensitivity.png)

В трипах есть мигающие картинки, скример, полноэкранное видео, спиральный шейдер и качание камеры.
В клиентских настройках можно отключить эффекты по отдельности или выключить все сразу через параметр `enabled` в разделе `trips`.

![Примечания](https://raw.githubusercontent.com/MASHINKA34/Hookah-Mod/main/docs/images/section_ru_notes.png)

- Часть текстур сделана с помощью ИИ-инструментов для изображений.
- Баги и предложения: [GitHub Issues](https://github.com/MASHINKA34/Hookah-Mod/issues)
