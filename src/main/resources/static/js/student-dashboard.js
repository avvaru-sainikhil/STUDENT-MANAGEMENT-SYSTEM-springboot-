window.addEventListener("DOMContentLoaded", async () => {
    try {
        const me = await apiCall("/auth/me");
        if (me.role !== "STUDENT") {
            window.location.href = "index.html";
            return;
        }
    } catch (e) {
        window.location.href = "index.html";
        return;
    }
    loadMyDetails();
});

async function loadMyDetails() {
    const card = document.getElementById("detailsCard");
    try {
        const s = await apiCall("/student/me");
        card.innerHTML = `
            ${s.profilePhotoUrl ? `<img src="${s.profilePhotoUrl}" style="width:100px; height:100px; border-radius:50%; object-fit:cover; margin-bottom:15px;">` : ""}
            <p><strong>Roll Number:</strong> ${s.rollNumber}</p>
            <p><strong>Name:</strong> ${s.name}</p>
            <p><strong>Age:</strong> ${s.age}</p>
            <p><strong>Phone Number:</strong> ${s.phoneNumber}</p>
            <p><strong>Email:</strong> ${s.email}</p>
            <p><strong>Semester:</strong> ${s.semester}</p>
            <p><strong>Branch:</strong> ${s.branch}</p>
            <p><strong>Backlogs:</strong> ${s.backlogs}</p>
            <p><strong>Attendance %:</strong> ${s.attendancePercentage}</p>
        `;
    } catch (err) {
        card.innerHTML = `<p class="error">Failed to load details: ${err.message}</p>`;
    }
}

function openChangePasswordModal() {
    document.getElementById("passwordModal").classList.add("active");
}

function closePasswordModal() {
    document.getElementById("passwordModal").classList.remove("active");
    document.getElementById("changePasswordForm").reset();
    document.getElementById("passwordError").textContent = "";
}

document.getElementById("changePasswordForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const passwordError = document.getElementById("passwordError");
    passwordError.textContent = "";

    const oldPassword = document.getElementById("oldPassword").value;
    const newPassword = document.getElementById("newPassword").value;

    try {
        await apiCall("/auth/change-password", "POST", { oldPassword, newPassword });
        alert("Password updated successfully");
        closePasswordModal();
    } catch (err) {
        passwordError.textContent = err.message;
    }
});

async function logout() {
    try {
        await apiCall("/auth/logout", "POST");
    } catch (e) {}
    window.location.href = "index.html";
}