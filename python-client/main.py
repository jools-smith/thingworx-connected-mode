# This is a sample Python script.
import threading
import time
import uuid
from asyncio import streams
from concurrent.futures import ThreadPoolExecutor, as_completed
from typing import Any

from Client import Client


# Press Shift+F10 to execute it or replace it with your code.
# Press Double Shift to search everywhere for classes, files, tool windows, actions, and settings.


def print_hi(name):
    # Use a breakpoint in the code line below to debug your script.
    print(f'Hi, {name}')  # Press Ctrl+F8 to toggle the breakpoint.

def caption(text):
    print()
    print(text)
    print("-" * len(text))
    print()

def get_server_id(client:Client, account_id:str) -> str:
    response = client.get_account_server(account_id)
    response.assert_ok()
    server = response.xml_stripped()
    return server["deviceId"]

def get_features(client:Client, server_id:str, host_id:str) -> list[dict[str, str | Any]]:
    response = client.get_features(server_id, host_id)
    response.assert_ok()

    features = response.json_content()
    payload = [
        {
            "name": feature["featureName"],
            "version": feature["featureVersion"],
            "count": "1" if feature["featureCount"] == "unlimited" else feature["featureCount"],
        }
        for feature in features
        if feature["featureName"] != "null"
    ]
    # print(payload)
    return payload


def run_test(client:Client, account_id:str):
    start = time.perf_counter()

    host_id = "-".join(
        str(uuid.uuid4()).replace("-", "")[i:i + 4]
            for i in range(0, 32, 4)
    ).upper()

    server_id = get_server_id(client, account_id)

    payload = get_features(client, server_id, host_id)

    response = client.activate_features(server_id, host_id, payload)
    response.assert_ok()

    response = client.get_binary_license(server_id, host_id)
    response.assert_ok()

    with open(f'{host_id}.bin', "wb") as file:
        file.write(response.raw_content())

    return host_id, threading.current_thread(), f"{time.perf_counter() - start:.3f}"

# Press the green button in the gutter to run the script.
if __name__ == '__main__':
    print_hi('ThingWorx Connected Mode Client...')

    client = Client("http", "localhost", 19090)

    caption("Liveness")
    response = client.get_actuator("health/liveness")
    response.assert_ok()
    print(response.response.status_code, response.json_content()["status"])

    caption("Readiness")
    response = client.get_actuator("health/readiness")
    response.assert_ok()
    print(response.response.status_code, response.json_content()["status"])

    caption("Version")
    response = client.get_version()
    response.assert_ok()
    print(response.response.headers.get("Content-Type", ""))
    print(response.response.status_code, response.text())

    account_id = "REVENERA-UAT-TEST"

    thread_count = 8
    test_count = 1 #1024 * 1024

    with ThreadPoolExecutor(max_workers=thread_count) as executor:

        futures = [
            executor.submit(run_test, client, account_id)
            for _ in range(test_count)
        ]

        for completed, future in enumerate(as_completed(futures), start=1):
            try:
                host_id, thread, duration  = future.result()

                print(
                    f"[{completed}/{len(futures)}] "
                    f"{host_id} {thread.name} {duration}",
                    flush=True
                )

            except Exception as e:
                print(
                    f"[{completed}/{len(futures)}] FAILED: {e}",
                    flush=True
                )

    # caption("Get License Details")
    # subprocess.run(
    #     [
    #         "cmd.exe",
    #         "/c",
    #         r"j:\flexnet_client-xt-java-x64_windows-2024.11.0\bin\tools\printbin.bat",
    #         f'{host_id}.bin'
    #     ],
    #     check=True
    # )