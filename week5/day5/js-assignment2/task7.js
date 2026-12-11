// Task 7: Fetch with Error Handling
const result = document.getElementById("result");

function getPost(id) {
  result.textContent = "Loading...";

  fetch(`https://jsonplaceholder.typicode.com/posts/${id}`)
    .then(res => {
      // Without this check a 404 would be treated as success
      if (!res.ok) {
        throw new Error("HTTP error, status " + res.status);
      }
      return res.json();
    })
    .then(post => {
      result.textContent = "";
      const title = document.createElement("h3");
      title.textContent = post.title;
      const body = document.createElement("p");
      body.textContent = post.body;
      result.append(title, body);
    })
    .catch(error => {
      console.log(error.message);
      // Show a friendly message (the 404 case from the assignment)
      result.textContent = error.message.includes("404")
        ? "Post not found (404)"
        : "Error: " + error.message;
    });
}

document.getElementById("getBtn").addEventListener("click", () => {
  getPost(document.getElementById("postId").value);
});

/*
  Why doesn't fetch() reject on a 404?
  fetch() only rejects when the request itself cannot complete (no network,
  DNS failure, blocked by CORS). A 404 is a valid HTTP response: the server
  answered, just with "not found". So the promise resolves with a Response
  whose res.ok is false, and we must check res.ok / res.status ourselves.
*/
