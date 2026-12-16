SELECT
    local_net_address,
    local_tcp_port,
    net_transport
FROM sys.dm_exec_connections
WHERE session_id = @@SPID;


EXEC master.dbo.xp_readerrorlog 0, 1, N'Server is listening on';


SELECT
    SERVERPROPERTY('InstanceName') AS InstanceName,
    SERVERPROPERTY('ProductVersion') AS ProductVersion,
    CONNECTIONPROPERTY('net_transport') AS ConnectionType,
    CONNECTIONPROPERTY('local_tcp_port') AS TcpPort;