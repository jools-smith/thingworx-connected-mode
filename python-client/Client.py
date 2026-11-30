from dataclasses import dataclass
from typing import Any

import requests

from ClientResponse import ClientResponse


@dataclass(frozen=True)
class Client:
    transport:str
    host:str
    port:int

    def get_host(self) -> str:
        return f"{self.transport}://{self.host}:{self.port}"

    def get_actuator(self, endpoint:str) -> ClientResponse:

        response = requests.get(
            f'{self.get_host()}/actuator/{endpoint}',
            headers={
                # "Authorization": "Bearer YOUR_ACCESS_TOKEN",
                "Accept": "application/json"
            },
            # params={"status": "active"},
            timeout=30
        )

        response.raise_for_status()

        return ClientResponse(response)

    def get_version(self) -> ClientResponse:

        response = requests.get(
            f'{self.get_host()}/thingworx/version',
            headers={
                "Accept": "text/plain"
            },
            timeout=30
        )

        response.raise_for_status()

        return ClientResponse(response)

    def get_account_server(self, account_id:str) -> ClientResponse:

        response = requests.get(
            f'{self.get_host()}/thingworx/account/{account_id}',
            headers={
                "Accept": "application/json"
            },
            timeout=30
        )

        response.raise_for_status()

        return ClientResponse(response)

    def get_preview_features(self, server_id:str, host_id:str) -> ClientResponse:

        response = requests.get(
            f'{self.get_host()}/thingworx/server/{server_id}/hostid/{host_id}',
            headers={
                "Accept": "application/json"
            },
            timeout=30
        )

        response.raise_for_status()

        return ClientResponse(response)

    def get_features(self, server_id: str, host_id: str) -> ClientResponse:
        response = requests.get(
            f'{self.get_host()}/thingworx/server/{server_id}/features',
            headers={
                "Accept": "application/json"
            },
            timeout=30
        )

        response.raise_for_status()

        return ClientResponse(response)

    from typing import Any
    import requests

    def activate_features(self, server_id: str, host_id: str, features: Any) -> ClientResponse:
        request = requests.Request(
            method="POST",
            url=f"{self.get_host()}/thingworx/server/{server_id}/hostid/{host_id}",
            headers={
                "Accept": "application/json"
            },
            json=features
        )

        with requests.Session() as session:
            response = session.send(
                request.prepare(),
                timeout=30
            )

        response.raise_for_status()

        return ClientResponse(response)

    def get_binary_license(self, server_id:str, host_id:str) -> ClientResponse:

        response = requests.post(
            f'{self.get_host()}/thingworx/server/{server_id}/hostid/{host_id}/license',
            headers={
                "ContentType": "application/json",
                "Accept": "application/json"
            },
            timeout=30
        )

        response.raise_for_status()

        return ClientResponse(response)