// Task 10: Parallel Requestes with Promise.all - User Dashboard

async function getUserDashboard(userId) {
    console.time("Fetch");
    try {
        const data = await Promise.all(
            [
                fetch("https://jsonplaceholder.typicode.com/users/" + userId).then(res => res.json()),
                fetch("https://jsonplaceholder.typicode.com/posts?userId=" + userId).then(res => res.json()),
                fetch("https://jsonplaceholder.typicode.com/todos?userId=" + userId).then(res => res.json())
            ]
        );
        console.log(data);
        document.getElementById("user").textContent = `User's name: ${data[0].username} | Company Name: ${data[0].company.name}`;
        document.getElementById("numPosts").textContent = `Number of posts: ${data[1].length}`;
        const postList = document.getElementById("postList");
        postList.innerHTML = "";
        for (let i = 0; i < 3 && i < data[1].length; i++) {
            const li = document.createElement("li");
            li.textContent = data[1][i].title;
            postList.appendChild(li);
        }
        document.getElementById("todos").textContent = `Number of To-Dos: ${data[2].length}`;
    } catch (err) {
        console.error(err);
        document.getElementById("user").textContent = `Request Failed: ${err.message}`;
    } finally {
        console.timeEnd("Fetch");
    }
}