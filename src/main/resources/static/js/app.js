let profileSelect;
let subscriptionsList;
let articleContainer;
let articleTitle;
let articlePublished;
let articleAuthor;
let articleCategories;
let articleExternalAttributes;
let articleAuthorWrapper;
let articleCategoriesWrapper;
let articleSummary;
let articleContents;
let activeSubscription = null;
let activeMessage = null;
let activeInbox = null;
let inboxList;
let pageCounter;

document.addEventListener("DOMContentLoaded", async () => {
    profileSelect = document.getElementById("profile-select");
    subscriptionsList = document.getElementById("subscriptions-list");
    inboxList = document.getElementById("inbox-list");
    pageCounter = document.getElementById("page-counter");

    articleContainer = document.getElementById("article");
    articleTitle = document.getElementById("article-title");
    articleUrl = document.getElementById("article-url");
    articlePublished = document.getElementById("article-published");
    articleAuthor = document.getElementById("article-author");
    articleCategories = document.getElementById("article-categories");
    articleAuthorWrapper = document.getElementById("article-author-wrapper");
    articleCategoriesWrapper = document.getElementById(
        "article-categories-wrapper",
    );
    articleExternalAttributes = document.getElementById(
        "article-external-attributes",
    );
    articleSummary = document.getElementById("article-summary");
    articleContents = document.getElementById("article-contents");

    const subscriptionError = document.getElementById("subscription-error");
    const subscriptionNameField = document.getElementById(
        "subscription-name-field",
    );
    const subscriptionUrlField = document.getElementById(
        "subscription-url-field",
    );
    const refreshInboxButton = document.getElementById("refresh-inbox-button");
    const subscribeButton = document.getElementById("subscribe-button");
    const unsubscribeButton = document.getElementById("unsubscribe-button");
    const markAsReadButton = document.getElementById("mark-as-read-button");
    const deleteMessageButton = document.getElementById(
        "delete-message-button",
    );
    const markAsUnreadButton = document.getElementById("mark-as-unread-button");
    const prevButton = document.getElementById("prev-button");
    const nextButton = document.getElementById("next-button");

    refreshInboxButton.addEventListener("click", async () => {
        if (activeSubscription === null) {
            return;
        }
        const subscriptionId = activeSubscription.getAttribute("data-id");
        updateInboxList(subscriptionId);
    });

    nextButton.addEventListener("click", async () => {
        if (activeSubscription === null) {
            return;
        }
        const subscriptionId = activeSubscription.getAttribute("data-id");
        if (inboxList.childNodes.length < 50) {
            return;
        }

        pageCounter.innerText = parseInt(pageCounter.innerText) + 1;

        updateInboxList(subscriptionId);
    });

    prevButton.addEventListener("click", async () => {
        if (activeSubscription === null) {
            return;
        }
        const subscriptionId = activeSubscription.getAttribute("data-id");
        if (pageCounter.innerText === "1") {
            return;
        }

        pageCounter.innerText = parseInt(pageCounter.innerText) - 1;

        updateInboxList(subscriptionId);
    });

    subscribeButton.addEventListener("click", async () => {
        if (
            subscriptionNameField.value.trim() === "" ||
            subscriptionUrlField.value.trim() === ""
        ) {
            return;
        }
        await ajax(`/api/v1/subscription`, {
            method: "POST",
            body: JSON.stringify({
                profileId: profileSelect.value,
                name: subscriptionNameField.value,
                url: subscriptionUrlField.value,
            }),
        })
            .then((response) => {
                let newSubscription = createSubscriptionElement(
                    response.id,
                    response.name,
                    response.unreadCount,
                );
                subscriptionsList.appendChild(newSubscription);
                subscriptionNameField.value = "";
                subscriptionUrlField.value = "";
            })
            .catch((e) => {
                console.error(e);
                subscriptionError.innerText = "Не удалось подписаться";
            });
    });

    unsubscribeButton.addEventListener("click", async () => {
        if (activeSubscription === null) {
            return;
        }
        let subscriptionId = activeSubscription.getAttribute("data-id");

        await ajax(`/api/v1/subscription/${subscriptionId}`, {
            method: "DELETE",
        })
            .then(() => {
                activeSubscription.remove();
                activeSubscription = null;
                inboxList.innerHTML = "";
                activeInbox = null;
            })
            .catch((e) => {
                console.error(e);
                subscriptionError.innerText = "Не удалось отписаться";
            });
    });

    markAsReadButton.addEventListener("click", async () => {
        if (activeSubscription === null) {
            return;
        }
        let subscriptionId = activeSubscription.getAttribute("data-id");

        await ajax(`/api/v1/subscription/${subscriptionId}`, {
            method: "POST",
        })
            .then(() => {
                activeSubscription.getElementsByClassName(
                    "subscription-unread-count badge",
                )[0].innerText = "0";
                for (var msg of inboxList.childNodes) {
                    if (!msg.childNodes[0].className.endsWith("unread")) {
                        continue;
                    }
                    msg.childNodes[0].className = "inbox-item";
                }
            })
            .catch((e) => {
                console.error(e);
                subscriptionError.innerText =
                    "Не удалось пометить всё как прочитанное";
            });
    });

    deleteMessageButton.addEventListener("click", async () => {
        if (activeMessage === null) {
            return;
        }
        let inboxId = activeMessage.getAttribute("data-id");

        await ajax(`/api/v1/inbox/${inboxId}`, {
            method: "DELETE",
        })
            .then(() => {
                activeMessage.remove();
                activeMessage = null;
                articleContainer.style.display = "none";
            })
            .catch((e) => {
                console.error(e);
                // subscriptionError.innerText = "Не удалось удалить сообщение";
            });
    });

    markAsUnreadButton.addEventListener("click", async () => {
        if (activeMessage === null) {
            return;
        }
        let inboxId = activeMessage.getAttribute("data-id");
        if (activeMessage.className.endsWith("unread")) {
            return;
        }

        await ajax(`/api/v1/inbox/${inboxId}`, {
            method: "PATCH",
            body: JSON.stringify({
                read: false,
            }),
        })
            .then(() => {
                activeSubscription.getElementsByClassName(
                    "subscription-unread-count badge",
                )[0].innerText =
                    parseInt(
                        activeSubscription.getElementsByClassName(
                            "subscription-unread-count badge",
                        )[0].innerText,
                    ) + 1;
                activeMessage.className += " unread";

                activeMessage.disabled = false;
                activeMessage = null;
                articleContainer.style.display = "none";
            })
            .catch((e) => {
                console.error(e);
                // subscriptionError.innerText =
                //     "Не удалось пометить как непрочитанное";
            });
    });

    await updateSubscriptionList();
});

async function updateArticle(data) {
    articleContainer.style.display = "block";
    articleTitle.innerText = data.title;
    articleTitle.href = data.url;
    articlePublished.innerText = localizeTimestamp(data.publishedAt);
    articleAuthorWrapper.style.display =
        data.author === null ? "none" : "inline";
    articleAuthor.innerText = data.author;
    articleCategoriesWrapper.style.display =
        data.categories.length == 0 ? "none" : "inline";
    articleCategories.innerText = data.categories.join((separator = ", "));
    articleSummary.style.display = data.summary === null ? "none" : "block";
    articleSummary.innerHTML = sanitizeHTML(data.summary);
    articleContents.style.display = data.contents === null ? "none" : "block";
    articleContents.innerHTML = sanitizeHTML(data.contents);

    articleExternalAttributes.innerHTML = "";
    if (data.externalAttributes !== null) {
        externalAttributes = JSON.parse(data.externalAttributes);
        if (externalAttributes.type == "hackerNews") {
            let scoreIcon = document.createElement("span");
            scoreIcon.className = "icon icon-arrow-shape-up";
            let score = document.createElement("span");
            score.innerText = externalAttributes.score;
            let comments = document.createElement("span");
            let commentsIcon = document.createElement("span");
            commentsIcon.className = "icon icon-comment";
            comments.innerText = externalAttributes.comments;

            articleExternalAttributes.appendChild(document.createTextNode("•"));
            articleExternalAttributes.appendChild(scoreIcon);
            articleExternalAttributes.appendChild(score);
            articleExternalAttributes.appendChild(document.createTextNode("•"));
            articleExternalAttributes.appendChild(commentsIcon);
            articleExternalAttributes.appendChild(comments);
        }
    }
}

async function updateInboxList(subscriptionId) {
    inboxList.innerHTML = "";

    await ajax(`/api/v1/feed/${subscriptionId}?page=${pageCounter.innerText}`)
        .then((response) => {
            activeInbox = response;
            idx = 0;
            for (var message of response) {
                let newMessage = createMessageElement(
                    message.id,
                    message.title,
                    message.publishedAt,
                    message.read,
                    idx,
                );
                inboxList.appendChild(newMessage);
                idx++;
            }
        })
        .catch((e) => {
            console.error(e);
            // subscriptionError.innerText = "Не удалось получить";
        });
}

async function updateSubscriptionList() {
    subscriptionsList.innerHTML = "";

    await ajax(`/api/v1/subscription?profileId=${profileSelect.value}`)
        .then((response) => {
            for (var subscription of response) {
                let newSubscription = createSubscriptionElement(
                    subscription.id,
                    subscription.name,
                    subscription.unreadCount,
                );
                subscriptionsList.appendChild(newSubscription);
            }
        })
        .catch((e) => {
            console.error(e);
            // subscriptionError.innerText = "Не удалось получить";
        });
}

function createSubscriptionElement(id, name, unreadCount) {
    let li = document.createElement("li");
    let button = document.createElement("button");
    button.className = "subscription";
    button.setAttribute("data-id", id);
    button.addEventListener("click", () => {
        const subscriptionId = button.getAttribute("data-id");
        if (activeSubscription !== null) {
            activeSubscription.disabled = false;
        }
        activeSubscription = button;
        activeSubscription.disabled = true;
        pageCounter.innerText = "1";
        activeMessage = null;
        articleContainer.style.display = "none";
        updateInboxList(subscriptionId);
    });
    let subTitle = document.createElement("span");
    subTitle.className = "subscription-title";
    subTitle.innerText = name;
    let subUnread = document.createElement("span");
    subUnread.className = "subscription-unread-count badge";
    subUnread.innerText = unreadCount;

    button.appendChild(subTitle);
    button.appendChild(subUnread);
    li.appendChild(button);

    return li;
}

function createMessageElement(id, title, publishedAt, read, idx) {
    let li = document.createElement("li");
    let button = document.createElement("button");
    button.className = "inbox-item " + (read ? "" : "unread");
    button.setAttribute("data-id", id);
    button.setAttribute("data-idx", idx);
    button.addEventListener("click", async () => {
        const inboxId = button.getAttribute("data-id");
        const inboxIdx = button.getAttribute("data-idx");
        if (activeMessage !== null) {
            activeMessage.disabled = false;
        }
        activeMessage = button;
        activeMessage.disabled = true;
        updateArticle(activeInbox[inboxIdx]);

        if (!button.className.endsWith("unread")) {
            return;
        }
        await ajax(`/api/v1/inbox/${inboxId}`, {
            method: "PATCH",
            body: JSON.stringify({
                read: true,
            }),
        })
            .then(() => {
                activeSubscription.getElementsByClassName(
                    "subscription-unread-count badge",
                )[0].innerText =
                    parseInt(
                        activeSubscription.getElementsByClassName(
                            "subscription-unread-count badge",
                        )[0].innerText,
                    ) - 1;
                activeMessage.className += "inbox-item";
            })
            .catch((e) => {
                console.error(e);
                // subscriptionError.innerText =
                //     "Не удалось пометить как прочитанное";
            });
    });
    let msgTitle = document.createElement("span");
    msgTitle.className = "message-title";
    msgTitle.innerText = title;
    let msgPublished = document.createElement("span");
    msgPublished.className = "message-published badge";
    msgPublished.innerText = localizeTimestamp(publishedAt);

    button.appendChild(msgTitle);
    button.appendChild(msgPublished);
    li.appendChild(button);

    return li;
}

function localizeTimestamp(iso) {
    return new Date(iso).toLocaleString();
}

function sanitizeHTML(dirtyHtml) {
    const parser = new DOMParser();
    const doc = parser.parseFromString('<div id="root"></div>', "text/html");
    // parse fragment inside a container to avoid doc-level nodes being executed
    const frag = parser.parseFromString(dirtyHtml, "text/html").body;
    const forbiddenTags = [
        "script",
        "style",
        "iframe",
        "object",
        "embed",
        "link",
        "meta",
        "svg",
        "math",
        "form",
        "input",
        "button",
    ];
    const walker = document.createTreeWalker(
        frag,
        NodeFilter.SHOW_ELEMENT,
        null,
        false,
    );
    const toRemove = [];
    while (walker.nextNode()) {
        const el = walker.currentNode;
        const tag = el.tagName.toLowerCase();
        if (forbiddenTags.includes(tag)) {
            toRemove.push(el);
            continue;
        }
        // remove event handlers and dangerous attributes
        [...el.attributes].forEach((attr) => {
            const name = attr.name.toLowerCase();
            const val = attr.value;
            if (name.startsWith("on")) {
                el.removeAttribute(attr.name);
                return;
            }
            if (["src", "href", "xlink:href", "formaction"].includes(name)) {
                const lower = (val || "").trim().toLowerCase();
                if (
                    !(
                        lower.startsWith("http:") ||
                        lower.startsWith("https:") ||
                        lower.startsWith("/")
                    )
                ) {
                    el.removeAttribute(attr.name);
                }
            }
            // remove style attribute to avoid CSS-based exfiltration (optional)
            if (name === "style") el.removeAttribute("style");
            // remove potentially dangerous attributes
            if (name === "srcdoc" || name === "sandbox" || name === "allow")
                el.removeAttribute(attr.name);
        });
    }
    toRemove.forEach((n) => n.remove());

    // Fix links: ensure safe target/rel for external links
    frag.querySelectorAll("a[href]").forEach((a) => {
        try {
            const href = a.getAttribute("href") || "";
            if (href.startsWith("http://") || href.startsWith("https://")) {
                a.setAttribute("rel", "noopener noreferrer");
                a.setAttribute("target", "_blank");
            }
        } catch (e) {}
    });

    // Return sanitized innerHTML of root fragment
    const container = doc.getElementById("root");
    [...frag.childNodes].forEach((n) =>
        container.appendChild(n.cloneNode(true)),
    );
    return container.innerHTML;
}

function escapeHtml(s) {
    return String(s)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}
