ИНСТРУКЦИЯ ПО ЗАПУСКУ И СБОРКЕ МОДА IDINAXYI (Minecraft 1.21.11 Fabric)

1. ДОБАВЬ ЗВУК:
   - Конвертируй звук из своего видео в формат .ogg (через любой онлайн-конвертер MP4 -> OGG).
   - Назови файл idinaxyi.ogg
   - Положи его по пути: src/main/resources/assets/idinaxyi/sounds/idinaxyi.ogg

2. КАК СОБРАТЬ ГОТОВЫЙ .JAR ФАЙЛ (2 простых способа):
   Способ А (через IntelliJ IDEA — самый простой):
   - Скачай и установи бесплатную IntelliJ IDEA Community Edition + JDK 21.
   - Открой эту распакованную папку в IntelliJ IDEA.
   - Подожди 2-3 минуты, пока Gradle автоматически скачает Minecraft 1.21.11 и Fabric.
   - Справа во вкладке Gradle нажми: idinaxyi -> Tasks -> build -> build.
   - Готовый мод появится в папке: build/libs/idinaxyi-1.0.0.jar

   Способ Б (через командную строку):
   - Скачай Gradle Wrapper или открой папку в терминале с установленным Gradle и выполни: gradle build

3. УСТАНОВКА НА СЕРВЕР И КЛИЕНТ:
   - Закинь idinaxyi-1.0.0.jar и Fabric API (1.21.11) в папку mods на сервере и у игроков.
