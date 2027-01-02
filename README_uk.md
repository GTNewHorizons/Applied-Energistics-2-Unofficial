[![Build Status](https://travis-ci.org/xsun2001/Applied-Energistics-2-Unofficial.svg?branch=rv3-1.7.10)](https://travis-ci.org/xsun2001/Applied-Energistics-2-Unofficial)
[![Build status](https://ci.appveyor.com/api/projects/status/dkc9k9fvpajb374f?svg=true)](https://ci.appveyor.com/project/xsun2001/applied-energistics-2-unofficial)
[![GitHub release](https://img.shields.io/github/release/xsun2001/Applied-Energistics-2-Unofficial.svg?style=flat)](https://github.com/xsun2001/Applied-Energistics-2-Unofficial/releases)

# Applied Energistics 2 Unofficial

🌐 **Мови:** [English](README.md) | [Українська](README_uk.md)

## Зміст

* [Про мод](#про-мод)
* [Контакти](#контакти)
* [Ліцензія](#ліцензія)
* [Завантаження](#завантаження)
* [Встановлення](#встановлення)
* [Звіти про проблеми](#звіти-про-проблеми)
* [Збирання](#збирання)
* [Участь у проєкті](#участь-у-проєкті)
* [API](#api-applied-energistics-2)
* [Локалізація](#локалізація-applied-energistics-2)
* [Подяки](#подяки)

## Про мод

>Мод про матерію, енергію та їх використання для підкорення світу.

Цей проєкт є форком Applied Energistics 2 від команди GTNH для Minecraft 1.7.10.

## Контакти

* [Вебсайт](https://appliedenergistics.github.io) _Цей вебсайт не містить жодної інформації про цю неофіційну версію._
* [GitHub](https://github.com/GTNewHorizons/Applied-Energistics-2-Unofficial)
* [Discord GTNH](https://discord.gg/gtnh)

## Ліцензія

* API Applied Energistics 2
  - (c) 2013 - 2015 AlgorithmX2 та ін.
  - [![License](https://img.shields.io/badge/License-MIT-red.svg?style=flat-square)](http://opensource.org/licenses/MIT)
* Applied Energistics 2
  - (c) 2013 - 2015 AlgorithmX2 та ін.
  - [![License](https://img.shields.io/badge/License-LGPLv3-blue.svg?style=flat-square)](https://raw.githubusercontent.com/AppliedEnergistics/Applied-Energistics-2/rv2/LICENSE)
* Текстури та моделі
  - (c) 2013 - 2015 AlgorithmX2 та ін.
  - [![License](https://img.shields.io/badge/License-CC%20BY--NC--SA%203.0-yellow.svg?style=flat-square)](https://creativecommons.org/licenses/by-nc-sa/3.0/)
* Текст і переклади
  - [![License](https://img.shields.io/badge/License-No%20Restriction-green.svg?style=flat-square)](https://creativecommons.org/publicdomain/zero/1.0/)

## Завантаження

CI-збірки доступні на [Jenkins](http://jenkins.usrv.eu:8080/job/Applied-Energistics).

## Встановлення

Щоб встановити цей мод, помістіть його в папку `minecraft/mods/`. Крім того, він вимагає [GTNHLib](https://github.com/GTNewHorizons/GTNHLib/releases) версії 0.11.14 або вище.

## Звіти про проблеми

Applied Energistics 2 вилітає, маєте пропозицію чи знайшли баг? Створіть звіт про проблему просто зараз!

1. Переконайтеся, що на ваше запитання ще не відповіли, проблему не виправлено, і ви використовуєте останню версію. Також подумайте, чи дійсно ваша проблема є обґрунтованою, перш ніж надсилати її.
2. Перейдіть на [сторінку проблем](https://github.com/GTNewHorizons/GT-New-Horizons-Modpack/issues) і натисніть [new issue](https://github.com/GTNewHorizons/GT-New-Horizons-Modpack/issues/new)
2.1 Або ж, якщо ви використовуєте AE2 поза збіркою GTNH, перейдіть на [сторінку проблем AE](https://github.com/GTNewHorizons/Applied-Energistics-2-Unofficial/issues) і натисніть [new issue](https://github.com/GTNewHorizons/Applied-Energistics-2-Unofficial/issues/new)
3. Введіть заголовок вашої проблеми (те, що коротко її описує), а потім створіть детальний опис.
    * Наступні деталі є обов’язковими. Їх відсутність може призвести до закриття звіту.
        * Версія AE2
        * Журнал збою, якщо повідомляєте про виліт (Будь ласка, використовуйте [pastebin](http://pastebin.com/))
            * Не публікуйте лише уривок, який ви вважаєте важливим, натомість:
            * Публікуйте повний журнал
        * Інші моди та їхні версії, якщо повідомляєте про конфлікт між AE та іншим модом
            * Також спробуйте оновити їх перед створенням звіту — можливо, проблему вже виправлено
        * Детальний опис багу або запропонованої функції
    * Щоб додатково допомогти у вирішенні вашої проблеми, спробуйте додати наступне (якщо застосовно):
        * Що очікувалося?
        * Як відтворити проблему?
            * Це дуже важлива деталь, яка дозволяє нам виправити баг значно швидше
        * Сервер чи Одиночна гра?
        * Знімки екрана або фотографії проблеми
        * Який модпак використовується та його версія?
            * Майте на увазі, що деякі модпаки можуть використовувати застарілу версію AE2
            * Якщо це так, вам слід повідомити про це розробникам вашого модпака
5. Натисніть `Submit New Issue` та чекайте на відповідь!

Надання якомога більшої кількості деталей допомагає нам швидше знайти та вирішити проблему, а вам — швидше отримати виправлену версію.

## Збирання

1. Клонуйте цей репозиторій через 
  - SSH `git clone git@github.com:GTNewHorizons/Applied-Energistics-2-Unofficial.git` або  
  - HTTPS `git clone https://github.com/GTNewHorizons/Applied-Energistics-2-Unofficial.git`
2. Налаштуйте робоче середовище 
  - Декомпільований вихідний код: `gradlew setupDecompWorkspace`
  - Обфускований вихідний код: `gradlew setupDevWorkspace`
3. Зберіть проєкт командою `gradlew build`. Jar-файл з’явиться у папці `build/libs`.
4. Для розробників ядра: Налаштування IDE
  - IntelliJ: Імпортуйте в IDE, а потім виконайте `gradlew genIntellijRuns`
  - Eclipse: виконайте `gradlew eclipse`
5. Для розробників аддонів: Виявлення Core-Mod
  - Щоб FML виявив AE у вашому середовищі розробки, додайте наступний параметр VM до вашого профілю запуску:
  - `-Dfml.coreMods.load=appeng.transformer.AppEngCore`

## Участь у проєкті

Перш ніж вносити значні зміни, варто спершу обговорити їх з нами, щоб не марнувати свій час.
Якщо ви все ще бажаєте зробити внесок у цей проєкт, ви можете зробити це через [запит на злиття](https://help.github.com/articles/creating-a-pull-request).

[Правила участі в проєкті](https://github.com/GTNewHorizons/Applied-Energistics-2-Unofficial/blob/master/CONTRIBUTING.md) містять детальнішу інформацію про такі речі, як використовуваний стиль коду, і їх також слід враховувати.

Ось кілька речей, про які варто пам’ятати, щоб ваш запит на злиття було схвалено:

* Запит на злиття має бути зосереджений на контенті. Будь-які запити на злиття, де зміни стосуються лише синтаксису, будуть відхилені.
* Використовуйте файл, який ви редагуєте, як орієнтир для стилю.
* Обміркуйте вашу функцію. [Настанови щодо пропозицій](http://ae-mod.info/Suggestion-Guidelines/)
  - Чи можлива ваша пропозиція з використанням Vanilla + AE2?
  - Переконайтеся, що ваша функція ще не перебуває в розробці або не була відхилена раніше.
  - Чи спрощує ваша функція іншу функцію AE2? Такі зміни не прийматимуться.
  - Якщо вашу функцію можна реалізувати за допомогою будь-якого популярного мода, спершу обговоріть це з нами.

З чого почати

1. Зробіть форк цього репозиторію
2. Клонуйте форк через
  * SSH `git clone git@github.com:<ваш_юзернейм>/Applied-Energistics-2.git` або 
  * HTTPS `git clone https://github.com/<ваш_юзернейм>/Applied-Energistics-2.git`
3. Внесіть зміни до коду
4. Додайте зміни до git: `git add -A`
5. Зробіть коміт змін у ваш клон: `git commit -m "<короткий опис змін>"`
6. Відправте зміни у ваш форк: `git push`
7. Створіть запит на злиття на GitHub
8. Дочекайтеся перевірки
9. Об’єднайте кілька комітів в один для чистішої історії

Якщо ви робите запити на злиття лише для одного файлу, GitHub підтримує швидкий спосіб без необхідності клонувати ваш форк. Також прочитайте про [синхронізацію](https://help.github.com/articles/syncing-a-fork), якщо плануєте робити внески на регулярній основі.

## API Applied Energistics 2

API для Applied Energistics 2. Він має відкритий вихідний код для обговорення змін, покращення документації та забезпечення кращої підтримки аддонів загалом.

Збірки для розробників та стандартні збірки також можна отримати на [Jenkins GTNH](http://jenkins.usrv.eu:8080/job/Applied-Energistics).

### Maven

Під час компіляції з використанням API AE2 ви можете використовувати залежності gradle, просто додайте:

    dependencies {
        compile "appeng:appliedenergistics2:rv_-_____-__:dev"
    }

або додайте рядок `compile` до наявного завдання `dependencies` у вашому `build.gradle`.

Де `__` заповнюються відповідними критеріями версії; AE2 доступний зі стандартного maven-репозиторію Forge, тому додаткові репозиторії не потрібні.

Приклад рядка: `appeng:appliedenergistics2:rv2-alpha-30:dev`

## Локалізація Applied Energistics 2

### Англійський текст

Файл `en_US` включено до цього репозиторію, виправлення друкарських помилок вітаються.

### Кодування

Файли повинні мати кодування UTF-8.

### Нові або оновлені переклади

Мовні файли розташовані в `/src/main/resources/assets/appliedenergistics2/lang/` і використовують [відповідний код локалі](http://minecraft.gamepedia.com/Language) як назву та `.lang` як розширення.

Щоб оновити переклад, відредагуйте відповідний файл і покращте/виправте наявний запис. Або скопіюйте будь-які записи з `en_US.lang` для відсутнього перекладу.

Щоб створити новий переклад, скопіюйте вміст `en_US.lang`, створіть новий файл із відповідною назвою та перекладіть його вашою мовою.

Будь ласка, майте на увазі, що ми використовуємо [форматування рядків](https://docs.oracle.com/javase/8/docs/api/java/util/Formatter.html) для передачі додаткових даних у текст для відображення.
Тому ви повинні зберігати такі частини, як `%s` або `%1$d%%`, що дозволяє нам замінювати їх правильними значеннями, тоді як ви все ще маєте можливість змінювати їхній порядок відповідно до правил граматики.
Для деяких мов це може бути неможливо. Якщо це так, будь ласка, зв’яжіться з нами.

### Прикінцеве зауваження

Якщо у вас виникли проблеми з локалізацією чогось, не соромтеся звертатися до нас в IRC, на каналі #AppliedEnergistics на Esper.net

Дякуємо всім, хто допомагає покращити локалізацію AE2.

## Подяки

Дякуємо:
 
* Notch та іншим за Minecraft
* Lex та іншим за MinecraftForge
* AlgorithmX2 за AppliedEnergistics2
* Усім [учасникам](https://github.com/GTNewHorizons/Applied-Energistics-2-Unofficial/graphs/contributors)
* Подяка [AE2 1.18](https://github.com/AppliedEnergistics/Applied-Energistics-2) за надані текстури.