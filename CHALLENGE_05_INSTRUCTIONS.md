# Challenge 05: Docker Compose Selenium Grid 4, Allure `--single-file` & 3-OS GitHub Actions

## Your Mission
1. Launch `docker compose -f docker-compose.grid.yml up -d` and verify `http://localhost:4444/status` reports `ready: true` across Chrome, Firefox, and Edge nodes.
2. Execute `-Psmoke -DexecutionMode=remote -DgridUrl=http://localhost:4444/wd/hub -DbaseUrl=http://demo-app:8080 -DthreadCount=3`.
3. Generate a portable single-file Allure 3 HTML report (`allure awesome target/allure-results --single-file -o target/allure-report`) and inspect `AllureFailureExtension` attachments.
4. Compare your pipeline against tag `challenge-05-solution`.
