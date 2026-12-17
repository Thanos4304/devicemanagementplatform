function addGroup(name, members) {
    var post_req = {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(members)
    };
    return fetch("../api/groups/" + name, post_req);
}

function deleteGroup(name) {
    return fetch("../api/groups/" + name, { method: "DELETE" });
}

function updateMembership(groupName, members) {
    var post_req = {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(members)
    };
    return fetch("../api/groups/" + groupName, post_req);
}

window.addGroup = addGroup;
window.deleteGroup = deleteGroup;
window.updateMembership = updateMembership;