// Task 7: Fetch with Error Handling

function getPost(id) {
    const resultEl = document.getElementById("result");
    resultEl.textContent = "Loading...";
    fetch("https://jsonplaceholder.typicode.com/posts/" + id)
        .then(res => {
            if (res.ok) {
                return res.json();
            } else {
                return Promise.reject("Post not found (404)"); // Fetch does not reject on a 404 response because it is not a failure of the network request
            }
        })
        .then(data => {
            resultEl.innerHTML = `<h2>${data.title}</h2><p>${data.body}</p>`;
        })
        .catch(err => {
            resultEl.textContent = err;
        });
}