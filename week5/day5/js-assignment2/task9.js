// Task 9: Rewrite with async / await
const result = document.getElementById("result");
const loading = document.getElementById("loading");

async function getPostAsync(id) {
  loading.style.display = "block"; // show "Loading..."
  result.textContent = "";
  try {
    const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${id}`);
    if (!res.ok) {
      throw new Error("HTTP error, status " + res.status);
    }
    const post = await res.json();

    const title = document.createElement("h3");
    title.textContent = post.title;
    const body = document.createElement("p");
    body.textContent = post.body;
    result.append(title, body);
  } catch (error) {
    console.log(error.message);
    result.textContent = error.message.includes("404")
      ? "Post not found (404)"
      : "Error: " + error.message;
  } finally {
    loading.style.display = "none"; // runs on success and on error
  }
}

// Loads posts 1, 2 and 3 one after another (each await waits for the previous)
async function loadPostsSequentially() {
  loading.style.display = "block";
  result.textContent = "";
  try {
    for (const id of [1, 2, 3]) {
      const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${id}`);
      if (!res.ok) {
        throw new Error("HTTP error, status " + res.status);
      }
      const post = await res.json();
      console.log(`Post ${id}:`, post.title); // printed as each one arrives

      const line = document.createElement("p");
      line.textContent = `Post ${id}: ${post.title}`;
      result.appendChild(line);
    }
  } catch (error) {
    result.textContent = "Error: " + error.message;
  } finally {
    loading.style.display = "none";
  }
}

document.getElementById("getBtn").addEventListener("click", () => {
  getPostAsync(document.getElementById("postId").value);
});
document.getElementById("seqBtn").addEventListener("click", loadPostsSequentially);
