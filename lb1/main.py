from datetime import datetime

from fastapi import FastAPI
from fastapi.responses import HTMLResponse


app = FastAPI()

categories = [
    {
        "id": 1,
        "name": "Python",
        "description": "Матеріали про мову Python",
    },
    {
        "id": 2,
        "name": "Web",
        "description": "Матеріали про веб-розробку",
    },
    {
        "id": 3,
        "name": "Databases",
        "description": "Матеріали про бази даних",
    },
]

articles = [
    {
        "title": "Основи Python",
        "category_id": 1,
        "published_at": datetime(2026, 3, 10),
        "comments_count": 3,
    },
    {
        "title": "Перший веб-додаток",
        "category_id": 2,
        "published_at": datetime(2026, 4, 5),
        "comments_count": 7,
    },
    {
        "title": "Робота з SQLite",
        "category_id": 3,
        "published_at": datetime(2026, 2, 21),
        "comments_count": 2,
    },
    {
        "title": "Маршрути у FastAPI",
        "category_id": 2,
        "published_at": datetime(2026, 5, 14),
        "comments_count": 5,
    },
]


@app.get("/", response_class=HTMLResponse)
def home():
    return """
    <!doctype html>
    <html lang="uk">
    <head>
        <meta charset="utf-8">
        <title>ЛБ1</title>
    </head>
    <body>
        <h1>Лабораторна робота 1</h1>
        <ul>
            <li><a href="/categories">Категорії</a></li>
            <li><a href="/articles">Статті</a></li>
        </ul>
    </body>
    </html>
    """


@app.get("/categories", response_class=HTMLResponse)
def category_list():
    rows = ""

    for category in categories:
        articles_count = 0

        for article in articles:
            if article["category_id"] == category["id"]:
                articles_count += 1

        rows += f"""
        <tr>
            <td>{category["name"]}</td>
            <td>{category["description"]}</td>
            <td>{articles_count}</td>
        </tr>
        """

    return f"""
    <!doctype html>
    <html lang="uk">
    <head>
        <meta charset="utf-8">
        <title>Категорії</title>
    </head>
    <body>
        <h1>Категорії</h1>
        <table border="1">
            <tr>
                <th>Назва</th>
                <th>Опис</th>
                <th>Кількість статей</th>
            </tr>
            {rows}
        </table>
    </body>
    </html>
    """


@app.get("/articles", response_class=HTMLResponse)
def article_list(sort: str = "date"):
    sorted_articles = articles.copy()

    for i in range(len(sorted_articles)):
        for j in range(i + 1, len(sorted_articles)):
            if sort == "comments":
                need_swap = (
                    sorted_articles[j]["comments_count"]
                    > sorted_articles[i]["comments_count"]
                )
            else:
                need_swap = (
                    sorted_articles[j]["published_at"]
                    > sorted_articles[i]["published_at"]
                )

            if need_swap:
                sorted_articles[i], sorted_articles[j] = (
                    sorted_articles[j],
                    sorted_articles[i],
                )

    rows = ""

    for article in sorted_articles:
        rows += f"""
        <tr>
            <td>{article["title"]}</td>
            <td>{article["published_at"].strftime("%d.%m.%Y")}</td>
            <td>{article["comments_count"]}</td>
        </tr>
        """

    return f"""
    <!doctype html>
    <html lang="uk">
    <head>
        <meta charset="utf-8">
        <title>Статті</title>
    </head>
    <body>
        <h1>Статті</h1>
        <p>
            <a href="/articles?sort=date">Сортувати за датою</a>
            <a href="/articles?sort=comments">Сортувати за кількістю коментарів</a>
        </p>
        <table border="1">
            <tr>
                <th>Назва</th>
                <th>Дата публікації</th>
                <th>Кількість коментарів</th>
            </tr>
            {rows}
        </table>
    </body>
    </html>
    """
