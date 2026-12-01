# This is a sample Python script.
import threading
import time
import uuid
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

from Client import Client
from LicensingWorkflow import LicensingWorkflow


def execute_workflow(workflow: LicensingWorkflow):
    start = time.perf_counter()

    device_id = "-".join(
        str(uuid.uuid4()).replace("-", "")[i:i + 4]
            for i in range(0, 32, 4)
    ).upper()

    workflow.reset(device_id)

    workflow.soap_get_server_id()

    workflow.rest_get_features()

    workflow.cmapi_activate_features()

    workflow.fne_generate_license()

    license_dir = Path("licenses")
    license_dir.mkdir(parents=True, exist_ok=True)

    with open(license_dir / f"{device_id}.bin", "wb") as file:
        file.write(workflow.get_license())

    return device_id, threading.current_thread(), f"{time.perf_counter() - start:.3f}"


def caption(text):
    print()
    print(text)
    print("-" * len(text))
    # print()

# Press the green button in the gutter to run the script.
if __name__ == '__main__':
    caption('ThingWorx Connected Mode Client')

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
    test_count = 8 * 2  #1024 * 1024

    with ThreadPoolExecutor(max_workers=thread_count) as executor:

        futures = [
            executor.submit(execute_workflow, LicensingWorkflow(client, account_id))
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