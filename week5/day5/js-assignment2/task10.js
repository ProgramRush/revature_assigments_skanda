// Task 10: Parallel Requests with Promise.all - User Dashboard
const result = document.getElementById("result");
const BASE = "https://jsonplaceholder.typicode.com";

// Helper: fetch a URL, check res.ok, return parsed JSON
async function getJSON(url) {
  const res = await fetch(url);
  if (!res.ok) {
    throw new Error(`Request failed (${res.status}): ${url}`);
  }
  return res.json();
}

async function showDashboard(id) {
  result.textContent = "Loading...";
  try {
    const urls = [
      `${BASE}/users/${id}`,
      `${BASE}/posts?userId=${id}`,
      `${BASE}/todos?userId=${id}`
    ];

    // --- Parallel: all three requests start at the same time ---
    console.time("Promise.all");
    const [user, posts, todos] = await Promise.all(urls.map(getJSON));
    console.timeEnd("Promise.all");

    // --- Sequential: each request waits for the previous one ---
    console.time("Sequential");
    await getJSON(urls[0]);
    await getJSON(urls[1]);
    await getJSON(urls[2]);
    console.timeEnd("Sequential");

    /*
      Result: Promise.all is usually about 2-3x faster, because its total
      time is roughly the slowest single request. Sequential awaits add the
      three times together. (Exact numbers depend on your network.)
    */

    // Build the dashboard
    result.textContent = "";
    const add = (tag, text) => {
      const el = document.createElement(tag);
      el.textContent = text;
      result.appendChild(el);
    };

    add("h2", user.name);
    add("p", "Company: " + user.company.name);
    add("p", "Number of posts: " + posts.length);
    add("h3", "First three post titles:");
    const list = document.createElement("ul");
    posts.slice(0, 3).forEach(p => {
      const li = document.createElement("li");
      li.textContent = p.title;
      list.appendChild(li);
    });
    result.appendChild(list);

    const done = todos.filter(t => t.completed).length;
    add("p", `Todos: ${done} of ${todos.length} completed`);
  } catch (error) {
    // Promise.all rejects if ANY request fails
    result.textContent = "Could not load dashboard: " + error.message;
    console.log(error);
  }
}

document.getElementById("showBtn").addEventListener("click", () => {
  showDashboard(document.getElementById("userId").value);
});
