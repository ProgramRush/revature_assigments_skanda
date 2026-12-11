// Task 5: Promise Chaining - Checkout Flow
function login(username) {
  return new Promise((resolve, reject) => {
    setTimeout(() => {
      if (!username) {
        reject(new Error("Login failed: username is empty"));
      } else {
        console.log("Logged in as", username);
        resolve({ id: 1, name: username });
      }
    }, 500);
  });
}

function getCart(user) {
  return new Promise(resolve => {
    setTimeout(() => {
      console.log("Loaded cart for", user.name);
      resolve([
        { item: "Pen", price: 20, qty: 5 },
        { item: "Book", price: 350, qty: 2 }
      ]);
    }, 500);
  });
}

function placeOrder(cart) {
  return new Promise(resolve => {
    setTimeout(() => {
      const total = cart.reduce((sum, i) => sum + i.price * i.qty, 0);
      resolve(`Receipt: ${cart.length} items, total ₹${total}`);
    }, 500);
  });
}

function checkout(username) {
  // Each .then() receives the result of the previous step
  return login(username)
    .then(user => getCart(user))
    .then(cart => placeOrder(cart))
    .then(receipt => console.log(receipt))
    .catch(err => console.log("Error:", err.message)); // single catch for the whole chain
}

// Run the valid case first, then the failing case
checkout("Asha")
  .then(() => {
    console.log("--- Empty username ---");
    // login rejects, so getCart and placeOrder are skipped (no "Loaded cart" line)
    return checkout("");
  });
