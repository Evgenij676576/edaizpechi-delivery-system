# Инструкция по загрузке проекта на GitHub

## Шаг 1: Создайте репозиторий на GitHub

1. Перейдите на https://github.com
2. Нажмите "+" → "New repository"
3. Название: `edaizpechi-delivery-system`
4. Описание: `Система управления доставкой еды`
5. Выберите **Public**
6. **НЕ** ставьте галочку "Initialize with README"
7. Нажмите "Create repository"

## Шаг 2: Свяжите локальный репозиторий с GitHub

Откройте Git Bash в папке проекта и выполните:

```bash
# Добавьте удаленный репозиторий (замените YOUR_USERNAME на ваш логин GitHub)
git remote add origin https://github.com/YOUR_USERNAME/edaizpechi-delivery-system.git

# Переименуйте ветку в main
git branch -M main

# Отправьте код на GitHub
git push -u origin main
```

## Шаг 3: Создайте второй репозиторий для отчета

1. На GitHub создайте новый репозиторий:
   - Название: `lab-work-2-report`
   - Поставьте галочку "Add a README file"
   - Нажмите "Create repository"

2. Клонируйте его:

```bash
cd ..
git clone https://github.com/YOUR_USERNAME/lab-work-2-report.git
cd lab-work-2-report
```

3. Создайте файл с результатами:

```bash
# Получите историю коммитов из первого репозитория
cd ../untitled
git log --all --decorate --oneline --graph > ../lab-work-2-report/git_history.txt

# Перейдите во второй репозиторий
cd ../lab-work-2-report

# Создайте файл отчета
notepad РЕЗУЛЬТАТЫ_РАБОТЫ.txt
```

4. В файле `РЕЗУЛЬТАТЫ_РАБОТЫ.txt` напишите:

```
Лабораторная работа №2 - Работа с Git и GitHub
Студент: Евгений
Дата: 03.03.2026

Репозиторий 1: https://github.com/YOUR_USERNAME/edaizpechi-delivery-system
Репозиторий 2: https://github.com/YOUR_USERNAME/lab-work-2-report

История коммитов (см. файл git_history.txt)

Выполненные команды:
- git init
- git add .
- git commit -m "..."
- git remote add origin [URL]
- git push -u origin main
- git clone [URL]
```

5. Загрузите на GitHub:

```bash
git add .
git commit -m "Добавлены результаты лабораторной работы"
git push origin main
```

## Готово!

Теперь у вас два репозитория на GitHub:
1. Основной проект
2. Отчет по лабораторной работе

Отправьте преподавателю ссылку на второй репозиторий.
