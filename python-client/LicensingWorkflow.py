from Client import Client

class LicensingWorkflow:
    @staticmethod
    def _feature_to_payload(feature):
        count = feature["featureCount"]

        return {
            "name": feature["featureName"],
            "version": feature["featureVersion"],
            "count": "1" if count == "unlimited" else count,
        }

    def __init__(self, client: Client, account_id: str):
        self._client = client
        self._account_id = account_id
        self._host_id = None
        self._server_id = None
        self._features = None
        self._license = None

    def reset(self, host_id:str):
        self._host_id = host_id
        self._server_id = None
        self._features = None
        self._license = None

    def soap_get_server_id(self):
        resp = self._client.get_account_server(self._account_id)
        resp.assert_ok()

        self._server_id = resp.xml_stripped()["deviceId"]

    def rest_get_features(self) :
        resp = self._client.get_features(self._server_id, self._host_id)
        resp.assert_ok()

        self._features = resp.json_content()

    def cmapi_activate_features(self) :
        payload = [
            self._feature_to_payload(feature)
            for feature in self._features
            if feature["featureName"] != "null"
        ]
        resp = self._client.activate_features(self._server_id, self._host_id, payload)
        resp.assert_ok()

    def fne_generate_license(self):
        resp = self._client.get_binary_license(self._server_id, self._host_id)
        resp.assert_ok()

        self._license = resp.raw_content()

    def get_license(self):
        return self._license
