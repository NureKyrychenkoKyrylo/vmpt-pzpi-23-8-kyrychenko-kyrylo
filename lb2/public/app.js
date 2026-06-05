const root = ReactDOM.createRoot(document.getElementById("root"));

function App() {
  const [users, setUsers] = React.useState([]);
  const [posts, setPosts] = React.useState([]);
  const [friendships, setFriendships] = React.useState([]);
  const [postUserId, setPostUserId] = React.useState("1");
  const [postText, setPostText] = React.useState("");
  const [commentUserId, setCommentUserId] = React.useState("1");
  const [commentText, setCommentText] = React.useState("");
  const [commentPostId, setCommentPostId] = React.useState("1");
  const [userId, setUserId] = React.useState("1");
  const [friendId, setFriendId] = React.useState("2");

  function loadData() {
    fetch("/api/users")
      .then(function (response) {
        return response.json();
      })
      .then(function (data) {
        setUsers(data);
      });

    fetch("/api/posts")
      .then(function (response) {
        return response.json();
      })
      .then(function (data) {
        setPosts(data);
      });

    fetch("/api/friendships")
      .then(function (response) {
        return response.json();
      })
      .then(function (data) {
        setFriendships(data);
      });
  }

  React.useEffect(function () {
    loadData();
  }, []);

  function createPost(event) {
    event.preventDefault();

    fetch("/api/posts", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: postUserId, text: postText })
    }).then(function () {
      setPostText("");
      loadData();
    });
  }

  function createComment(event) {
    event.preventDefault();

    fetch("/api/posts/" + commentPostId + "/comments", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: commentUserId, text: commentText })
    }).then(function () {
      setCommentText("");
      loadData();
    });
  }

  function createFriendship(event) {
    event.preventDefault();

    fetch("/api/friendships", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: userId, friendId: friendId })
    }).then(function () {
      loadData();
    });
  }

  function userOptions() {
    return users.map(function (user) {
      return React.createElement("option", { key: user.id, value: user.id }, user.name);
    });
  }

  return React.createElement(
    "main",
    null,
    React.createElement("h1", null, "Соціальна мережа"),
    React.createElement(
      "section",
      null,
      React.createElement("h2", null, "Користувачі"),
      React.createElement(
        "ul",
        null,
        users.map(function (user) {
          return React.createElement("li", { key: user.id }, user.name);
        })
      )
    ),
    React.createElement(
      "section",
      null,
      React.createElement("h2", null, "Пости"),
      posts.map(function (post) {
        return React.createElement(
          "article",
          { key: post.id },
          React.createElement("h3", null, post.author),
          React.createElement("p", null, post.text),
          React.createElement("strong", null, "Коментарі"),
          React.createElement(
            "ul",
            null,
            post.comments.map(function (comment) {
              return React.createElement(
                "li",
                { key: comment.id },
                comment.author + ": " + comment.text
              );
            })
          )
        );
      })
    ),
    React.createElement(
      "section",
      null,
      React.createElement("h2", null, "Створити пост"),
      React.createElement(
        "form",
        { onSubmit: createPost },
        React.createElement("select", {
          value: postUserId,
          onChange: function (event) {
            setPostUserId(event.target.value);
          }
        }, userOptions()),
        React.createElement("input", {
          value: postText,
          onChange: function (event) {
            setPostText(event.target.value);
          },
          placeholder: "Текст поста"
        }),
        React.createElement("button", null, "Додати")
      )
    ),
    React.createElement(
      "section",
      null,
      React.createElement("h2", null, "Додати коментар"),
      React.createElement(
        "form",
        { onSubmit: createComment },
        React.createElement("select", {
          value: commentPostId,
          onChange: function (event) {
            setCommentPostId(event.target.value);
          }
        }, posts.map(function (post) {
          return React.createElement("option", { key: post.id, value: post.id }, post.text);
        })),
        React.createElement("select", {
          value: commentUserId,
          onChange: function (event) {
            setCommentUserId(event.target.value);
          }
        }, userOptions()),
        React.createElement("input", {
          value: commentText,
          onChange: function (event) {
            setCommentText(event.target.value);
          },
          placeholder: "Текст коментаря"
        }),
        React.createElement("button", null, "Коментувати")
      )
    ),
    React.createElement(
      "section",
      null,
      React.createElement("h2", null, "Дружні зв'язки"),
      React.createElement(
        "form",
        { onSubmit: createFriendship },
        React.createElement("select", {
          value: userId,
          onChange: function (event) {
            setUserId(event.target.value);
          }
        }, userOptions()),
        React.createElement("select", {
          value: friendId,
          onChange: function (event) {
            setFriendId(event.target.value);
          }
        }, userOptions()),
        React.createElement("button", null, "Додати зв'язок")
      ),
      React.createElement(
        "ul",
        null,
        friendships.map(function (friendship) {
          return React.createElement(
            "li",
            { key: friendship.id },
            friendship.user + " — " + friendship.friend
          );
        })
      )
    )
  );
}

root.render(React.createElement(App));
