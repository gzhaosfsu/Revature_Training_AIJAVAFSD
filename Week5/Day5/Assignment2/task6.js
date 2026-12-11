// Task 6: Fetch GET - User Directory
function loadUsers() {
    const resultEl = document.getElementById("result");
    resultEl.textContent = "Loading...";
    fetch("https://jsonplaceholder.typicode.com/users")
        .then(res => res.json())
        .then(data => {
            resultEl.textContent = "";
            data.forEach(user => {
                const userEl = document.createElement("p");
                userEl.textContent = `Name: ${user.name} | Email: ${user.email} | City: ${user.address.city}`;
                resultEl.appendChild(userEl);
            });

        })
        .catch(err => {
            resultEl.textContent = "Request failed: " + err;
        });
}