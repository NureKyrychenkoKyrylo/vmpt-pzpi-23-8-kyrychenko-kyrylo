const express = require("express");

const app = express();
const port = 3000;

app.use(express.json());
app.use(express.static("public"));
app.use("/react", express.static("node_modules/react/umd"));
app.use("/react-dom", express.static("node_modules/react-dom/umd"));

let users = [
  { id: 1, name: "Кирило" },
  { id: 2, name: "Анна" },
  { id: 3, name: "Максим" }
];

let posts = [
  {
    id: 1,
    userId: 1,
    text: "Перший пост у соціальній мережі",
    comments: [
      { id: 1, userId: 2, text: "Гарний початок!" }
    ]
  },
  {
    id: 2,
    userId: 2,
    text: "Сьогодні вивчаю Express та React",
    comments: []
  }
];

let friendships = [
  { id: 1, userId: 1, friendId: 2 }
];

function findUserName(userId) {
  for (let i = 0; i < users.length; i++) {
    if (users[i].id === userId) {
      return users[i].name;
    }
  }

  return "Невідомий користувач";
}

function getPostsWithAuthors() {
  let result = [];

  for (let i = 0; i < posts.length; i++) {
    let comments = [];

    for (let j = 0; j < posts[i].comments.length; j++) {
      comments.push({
        id: posts[i].comments[j].id,
        userId: posts[i].comments[j].userId,
        author: findUserName(posts[i].comments[j].userId),
        text: posts[i].comments[j].text
      });
    }

    result.push({
      id: posts[i].id,
      userId: posts[i].userId,
      author: findUserName(posts[i].userId),
      text: posts[i].text,
      comments: comments
    });
  }

  return result;
}

app.get("/api/users", function (req, res) {
  res.json(users);
});

app.get("/api/posts", function (req, res) {
  res.json(getPostsWithAuthors());
});

app.get("/api/friendships", function (req, res) {
  let result = [];

  for (let i = 0; i < friendships.length; i++) {
    result.push({
      id: friendships[i].id,
      user: findUserName(friendships[i].userId),
      friend: findUserName(friendships[i].friendId)
    });
  }

  res.json(result);
});

app.post("/api/posts", function (req, res) {
  let post = {
    id: posts.length + 1,
    userId: Number(req.body.userId),
    text: req.body.text,
    comments: []
  };

  posts.push(post);
  res.json(post);
});

app.post("/api/posts/:id/comments", function (req, res) {
  let postId = Number(req.params.id);

  for (let i = 0; i < posts.length; i++) {
    if (posts[i].id === postId) {
      let comment = {
        id: posts[i].comments.length + 1,
        userId: Number(req.body.userId),
        text: req.body.text
      };

      posts[i].comments.push(comment);
      res.json(comment);
      return;
    }
  }

  res.status(404).json({ message: "Пост не знайдено" });
});

app.post("/api/friendships", function (req, res) {
  let friendship = {
    id: friendships.length + 1,
    userId: Number(req.body.userId),
    friendId: Number(req.body.friendId)
  };

  friendships.push(friendship);
  res.json(friendship);
});

app.listen(port, function () {
  console.log("Server started on http://127.0.0.1:" + port);
});
