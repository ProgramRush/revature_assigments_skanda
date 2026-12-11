// Task 4: Create a Promise - Check Stock
const stock = { pen: 10, book: 3, bag: 0 };

function checkStock(item, qty) {
  return new Promise((resolve, reject) => {
    // Simulate a 1-second delay (like a server call)
    setTimeout(() => {
      if (stock[item] >= qty) {
        resolve(`${qty} ${item}(s) available`);
      } else {
        reject(new Error("Out of stock: " + item));
      }
    }, 1000);
  });
}

console.log("Checking stock...");

checkStock("pen", 5)
  .then(msg => console.log(msg))
  .catch(err => console.log(err.message))
  .finally(() => console.log("Stock check complete"));

checkStock("book", 5) // only 3 in stock -> rejected
  .then(msg => console.log(msg))
  .catch(err => console.log(err.message))
  .finally(() => console.log("Stock check complete"));

checkStock("bag", 1)  // 0 in stock -> rejected
  .then(msg => console.log(msg))
  .catch(err => console.log(err.message))
  .finally(() => console.log("Stock check complete"));

console.log("Requests sent, waiting...");

/*
  Order of output:
  1. "Checking stock..." and "Requests sent, waiting..." print first.
     JavaScript does not wait for the timers; the rest of the synchronous
     code runs to the end first.
  2. About 1 second later the three timers fire (all started together, so
     they run in parallel and fire in order). For each one, the
     .then()/.catch() message prints, followed by its own .finally() message.
*/
