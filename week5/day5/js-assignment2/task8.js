// Task 8: Fetch POST - Create a Post
const newPost = {
  title: "My first post",
  body: "Learning fetch with JSONPlaceholder",
  userId: 1
};

fetch("https://jsonplaceholder.typicode.com/posts", {
  method: "POST",
  headers: { "Content-Type": "application/json" }, // tells the server the body is JSON
  body: JSON.stringify(newPost)                    // object -> JSON string
})
  .then(res => {
    console.log("Status:", res.status);
    if (!res.ok) {
      throw new Error("Request failed with status " + res.status);
    }
    return res.json();
  })
  .then(data => {
    console.log("Server response:", data);
    console.log("New post id:", data.id);
  })
  .catch(error => console.log("Error:", error.message));

/*
  Status code: 201 means "Created" - the server accepted the request and
  created a new resource. (200 would mean a plain OK.)
  Note: JSONPlaceholder only simulates the create, so the post is not
  really saved and the id (101) is always the same.
*/
