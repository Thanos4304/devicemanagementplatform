class MembersTable extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            newGroupName: "",
            newGroupMembers: ""
        };
    }

    handleCheckbox(plug, group) {
        var members = (group.members || []).map(m => typeof m === 'object' ? m.name : m);
        var isMember = members.includes(plug.name);
        var updatedMembers = isMember
            ? members.filter(m => m !== plug.name)
            : [...members, plug.name];
        updateMembership(group.name, updatedMembers)
            .then(() => this.props.refresh())
            .catch(err => console.error("MembersTable: checkbox error", err));
    }

    handleDeleteGroup(groupName) {
        deleteGroup(groupName)
            .then(() => this.props.refresh())
            .catch(err => console.error("MembersTable: delete group error", err));
    }

    handleRemoveFromAll(plugName) {
        var promises = this.props.groups.map(group => {
            var members = (group.members || [])
                .map(m => typeof m === 'object' ? m.name : m)
                .filter(m => m !== plugName);
            return updateMembership(group.name, members);
        });
        Promise.all(promises)
            .then(() => this.props.refresh())
            .catch(err => console.error("MembersTable: remove from all error", err));
    }

    handleGroupAction(groupName, action) {
        fetch("../api/groups/" + groupName + "?action=" + action)
            .then(() => this.props.refresh())
            .catch(err => console.error("MembersTable: group action error", err));
    }

    handleAddGroup() {
        var name = this.state.newGroupName.trim();
        var members = this.state.newGroupMembers
            .split(",")
            .map(m => m.trim())
            .filter(m => m.length > 0);
        if (!name) return;
        addGroup(name, members)
            .then(() => {
                this.setState({ newGroupName: "", newGroupMembers: "" });
                this.props.refresh();
            })
            .catch(err => console.error("MembersTable: add group error", err));
    }

    render() {
        var plugs = this.props.plugs;
        var groups = this.props.groups;
        var totalCols = groups.length + 2;

        if (groups.length === 0) {
            return (
                <div>
                    <p>There are no groups.</p>
                    <div>
                        <label>Group Name </label>
                        <input
                            type="text"
                            value={this.state.newGroupName}
                            onChange={e => this.setState({ newGroupName: e.target.value })} />
                        <label> Members </label>
                        <input
                            type="text"
                            size="60"
                            value={this.state.newGroupMembers}
                            onChange={e => this.setState({ newGroupMembers: e.target.value })}
                            placeholder="e.g. a,b,c" />
                        <button
                            className="btn btn-primary"
                            onClick={() => this.handleAddGroup()}>
                            Add/Replace
                        </button>
                    </div>
                </div>
            );
        }

        return (
            <table className="table table-striped table-bordered">
                <thead>
                    <tr>
                        <th rowSpan="3" width="10%">Members</th>
                        <th colSpan={groups.length}>Groups</th>
                        <th rowSpan="3" width="10%">Remove from All Groups</th>
                    </tr>
                    <tr>
                        {groups.map(group => (
                            <th key={group.name}>
                                <button className="btn btn-primary btn-block">
                                    {group.name}
                                </button>
                            </th>
                        ))}
                    </tr>
                    <tr>
                        {groups.map(group => (
                            <th key={group.name}>
                                <button
                                    className="btn btn-success btn-sm"
                                    onClick={() => this.handleGroupAction(group.name, "on")}>
                                    Switch On
                                </button>
                                <button
                                    className="btn btn-warning btn-sm"
                                    onClick={() => this.handleGroupAction(group.name, "off")}>
                                    Switch Off
                                </button>
                                <button
                                    className="btn btn-info btn-sm"
                                    onClick={() => this.handleGroupAction(group.name, "toggle")}>
                                    Toggle
                                </button>
                            </th>
                        ))}
                    </tr>
                </thead>
                <tbody>
                    {plugs.map(plug => (
                        <tr key={plug.name}>
                            <td>
                                <button className="btn btn-primary btn-block">
                                    {plug.name}
                                </button>
                            </td>
                            {groups.map(group => (
                                <td key={group.name}>
                                    <input
                                        type="checkbox"
                                        checked={(group.members || []).some(m => (typeof m === 'object' ? m.name : m) === plug.name)}
                                        onChange={() => this.handleCheckbox(plug, group)} />
                                </td>
                            ))}
                            <td>
                                <button
                                    className="btn btn-danger btn-block"
                                    onClick={() => this.handleRemoveFromAll(plug.name)}>
                                    X
                                </button>
                            </td>
                        </tr>
                    ))}
                    <tr>
                        <td></td>
                        {groups.map(group => (
                            <td key={group.name}>
                                <button
                                    className="btn btn-danger btn-block"
                                    onClick={() => this.handleDeleteGroup(group.name)}>
                                    X
                                </button>
                            </td>
                        ))}
                        <td></td>
                    </tr>
                    <tr>
                        <td colSpan={totalCols}>
                            <label>Group Name </label>
                            <input
                                type="text"
                                value={this.state.newGroupName}
                                onChange={e => this.setState({ newGroupName: e.target.value })} />
                            <label> Members </label>
                            <input
                                type="text"
                                size="60"
                                value={this.state.newGroupMembers}
                                onChange={e => this.setState({ newGroupMembers: e.target.value })}
                                placeholder="e.g. a,b,c" />
                            <button
                                className="btn btn-primary"
                                onClick={() => this.handleAddGroup()}>
                                Add/Replace
                            </button>
                        </td>
                    </tr>
                </tbody>
            </table>
        );
    }
}
window.MembersTable = MembersTable;