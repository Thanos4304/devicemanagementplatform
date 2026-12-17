class MembersApp extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            plugs: [],
            groups: []
        };
    }

    refresh() {
        fetch("../api/plugs")
            .then(rsp => rsp.json())
            .then(data => {
                if (Array.isArray(data))
                    this.setState({ plugs: data });
            })
            .catch(err => console.error("MembersApp: error getting plugs", err));

        fetch("../api/groups")
            .then(rsp => rsp.json())
            .then(data => {
                if (Array.isArray(data))
                    this.setState({ groups: data });
            })
            .catch(err => console.error("MembersApp: error getting groups", err));
    }

    componentDidMount() {
        this.refresh();
        window.setInterval(() => this.refresh(), 1000);
    }

    render() {
        return (
            <div className="container">
                <div className="row">
                    <div className="col-sm-12">
                        <h2>Manage Groups and Members</h2>
                        <MembersTable
                            plugs={this.state.plugs}
                            groups={this.state.groups}
                            refresh={() => this.refresh()} />
                    </div>
                </div>
            </div>
        );
    }
}
window.MembersApp = MembersApp;