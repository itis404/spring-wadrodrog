document.addEventListener("DOMContentLoaded", () => {
    const profileSelect = document.getElementById("profile-select");
    const profileError = document.getElementById("profile-error");
    const profileNameField = document.getElementById("profile-name-field");
    const renameProfileButton = document.getElementById("rename-profile");
    const createProfileButton = document.getElementById("create-profile");
    const deleteProfileButton = document.getElementById("delete-profile");

    profileSelect.addEventListener("change", () => {
        document.cookie = `profile=${profileSelect.value}; Path=/; Max-Age=2592000; Secure; SameSite=Lax`;
        location.reload();
    });

    renameProfileButton.addEventListener("click", async () => {
        if (profileNameField.value.trim() === "") {
            return;
        }
        await ajax(`/api/v1/profile/${profileSelect.value}`, {
            method: "PATCH",
            body: JSON.stringify({
                name: profileNameField.value,
            }),
        })
            .then(() => {
                location.reload();
            })
            .catch((e) => {
                console.error(e);
                profileError.innerText = "Не удалось переименовать профиль";
            });
    });

    createProfileButton.addEventListener("click", async () => {
        if (profileNameField.value.trim() === "") {
            return;
        }
        await ajax(`/api/v1/profile`, {
            method: "POST",
            body: JSON.stringify({
                name: profileNameField.value,
            }),
        })
            .then((response) => {
                document.cookie = `profile=${response.id}; Path=/; Max-Age=2592000; Secure; SameSite=Lax`;
                location.reload();
            })
            .catch((e) => {
                console.error(e);
                profileError.innerText = "Не удалось создать профиль";
            });
    });

    deleteProfileButton.addEventListener("click", async () => {
        await ajax(`/api/v1/profile/${profileSelect.value}`, {
            method: "DELETE",
        })
            .then(() => {
                location.reload();
            })
            .catch((e) => {
                console.error(e);
                profileError.innerText = "Не удалось удалить профиль";
            });
    });
});
