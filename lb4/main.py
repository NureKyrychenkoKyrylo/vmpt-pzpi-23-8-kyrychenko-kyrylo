from contextlib import asynccontextmanager

from fastapi import Depends, FastAPI, HTTPException
from fastapi.responses import HTMLResponse
from pydantic import BaseModel
from sqlalchemy import Column, ForeignKey, Integer, String, Text, UniqueConstraint, create_engine
from sqlalchemy.orm import Session, declarative_base, relationship, sessionmaker


DATABASE_URL = "sqlite:///./social_network.db"

engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})
SessionLocal = sessionmaker(bind=engine)
Base = declarative_base()


class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    username = Column(String(50), unique=True, nullable=False)
    full_name = Column(String(100), nullable=False)

    posts = relationship("Post", back_populates="user")
    comments = relationship("Comment", back_populates="user")
    likes = relationship("Like", back_populates="user")


class Friend(Base):
    __tablename__ = "friends"
    __table_args__ = (UniqueConstraint("user_id", "friend_id"),)

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    friend_id = Column(Integer, ForeignKey("users.id"), nullable=False)


class Post(Base):
    __tablename__ = "posts"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    text = Column(Text, nullable=False)

    user = relationship("User", back_populates="posts")
    comments = relationship("Comment", back_populates="post")
    likes = relationship("Like", back_populates="post")


class Comment(Base):
    __tablename__ = "comments"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    post_id = Column(Integer, ForeignKey("posts.id"), nullable=False)
    text = Column(Text, nullable=False)

    user = relationship("User", back_populates="comments")
    post = relationship("Post", back_populates="comments")


class Like(Base):
    __tablename__ = "likes"
    __table_args__ = (UniqueConstraint("user_id", "post_id"),)

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    post_id = Column(Integer, ForeignKey("posts.id"), nullable=False)

    user = relationship("User", back_populates="likes")
    post = relationship("Post", back_populates="likes")


class PostCreate(BaseModel):
    user_id: int
    text: str


class CommentCreate(BaseModel):
    user_id: int
    text: str


def get_db():
    db = SessionLocal()

    try:
        yield db
    finally:
        db.close()


def seed_data(db):
    users_count = db.query(User).count()

    if users_count > 0:
        return

    user1 = User(username="kyrylo", full_name="Кирило Кириченко")
    user2 = User(username="anna", full_name="Анна Іванова")
    user3 = User(username="max", full_name="Максим Петренко")

    db.add_all([user1, user2, user3])
    db.commit()

    post = Post(user_id=user1.id, text="Перший пост у соціальній мережі")
    db.add(post)
    db.commit()

    db.add(Friend(user_id=user1.id, friend_id=user2.id))
    db.add(Comment(user_id=user2.id, post_id=post.id, text="Гарний пост!"))
    db.add(Like(user_id=user3.id, post_id=post.id))
    db.commit()


@asynccontextmanager
async def lifespan(app):
    Base.metadata.create_all(bind=engine)

    db = SessionLocal()
    seed_data(db)
    db.close()

    yield


app = FastAPI(lifespan=lifespan)


@app.get("/", response_class=HTMLResponse)
def home():
    return """
    <!doctype html>
    <html lang="uk">
    <head>
        <meta charset="utf-8">
        <title>ЛБ4</title>
    </head>
    <body>
        <h1>Лабораторна робота 4</h1>
        <ul>
            <li><a href="/users">Користувачі</a></li>
            <li><a href="/posts">Пости</a></li>
            <li><a href="/docs">Документація API</a></li>
        </ul>
    </body>
    </html>
    """


@app.get("/users")
def get_users(db: Session = Depends(get_db)):
    return db.query(User).all()


@app.get("/posts")
def get_posts(db: Session = Depends(get_db)):
    posts = db.query(Post).all()
    result = []

    for post in posts:
        comments = []

        for comment in post.comments:
            comments.append(
                {
                    "id": comment.id,
                    "author": comment.user.full_name,
                    "text": comment.text,
                }
            )

        result.append(
            {
                "id": post.id,
                "author": post.user.full_name,
                "text": post.text,
                "likes": len(post.likes),
                "comments": comments,
            }
        )

    return result


@app.post("/posts")
def create_post(post_data: PostCreate, db: Session = Depends(get_db)):
    user = db.query(User).filter(User.id == post_data.user_id).first()

    if user is None:
        raise HTTPException(status_code=404, detail="Користувача не знайдено")

    post = Post(user_id=post_data.user_id, text=post_data.text)
    db.add(post)
    db.commit()
    db.refresh(post)

    return post


@app.post("/posts/{post_id}/comments")
def create_comment(
    post_id: int,
    comment_data: CommentCreate,
    db: Session = Depends(get_db),
):
    user = db.query(User).filter(User.id == comment_data.user_id).first()
    post = db.query(Post).filter(Post.id == post_id).first()

    if user is None:
        raise HTTPException(status_code=404, detail="Користувача не знайдено")

    if post is None:
        raise HTTPException(status_code=404, detail="Пост не знайдено")

    comment = Comment(
        user_id=comment_data.user_id,
        post_id=post_id,
        text=comment_data.text,
    )

    db.add(comment)
    db.commit()
    db.refresh(comment)

    return comment
