// Task 6: Fetch GET - User Directory
const result = document.getElementById("result");

function loadUsers() {
  result.textContent = "Loading..."; // shown while the request is in progress

  fetch("https://jsonplaceholder.typicode.com/users")
    .then(response => {
      // fetch only rejects on network failure, so check res.ok ourselves
      if (!response.ok) {
        throw new Error("Request failed with status " + response.status);
      }
      return response.json(); // convert the body to a JS array
    })
    .then(users => {
      result.textContent = ""; // clear "Loading..."
      users.forEach(user => {
        // Build a card with createElement + textContent (safe, no innerHTML)
        const card = document.createElement("div");
        card.className = "card";

        const name = document.createElement("h3");
        name.textContent = user.name;

        const email = document.createElement("p");
        email.textContent = "Email: " + user.email;

        const city = document.createElement("p");
        city.textContent = "City: " + user.address.city;

        card.append(name, email, city);
        result.appendChild(card);
      });
    })
    .catch(error => {
      result.textContent = "Error: " + error.message;
      console.log(error);
    });
}

document.getElementById("loadBtn").addEventListener("click", loadUsers);
