import xml.etree.ElementTree as ET
from dataclasses import dataclass, field
from typing import Any

from requests import Response

def xml_to_dict(element):
    # Remove namespace: {namespace}tag -> tag
    tag = element.tag.split("}")[-1]

    children = list(element)

    if not children:
        return {tag: element.text}

    result = {}

    for child in children:
        child_dict = xml_to_dict(child)
        child_tag, child_value = next(iter(child_dict.items()))

        if child_tag in result:
            # Handle repeated elements
            if not isinstance(result[child_tag], list):
                result[child_tag] = [result[child_tag]]
            result[child_tag].append(child_value)
        else:
            result[child_tag] = child_value

    return {tag: result}

@dataclass(frozen=True)
class ClientResponse:
    response: Response

    def assert_status_code(self, code: int):
        assert self.response.status_code == code, f"status code is not {code}"

    def assert_ok(self, ):
        self.assert_status_code(200)

    def json_content(self):
        return self.response.json()

    def raw_content(self) -> bytes:
        return self.response.content

    def text(self):
        return self.response.text

    def xml_stripped(self) -> dict:
        root = ET.fromstring(self.response.text)

        def strip_namespace(tag):
            return tag.split("}")[-1]

        return {
            strip_namespace(element.tag): element.text
            for element in root.iter()
            if element.text and element.text.strip()
        }

    def xml_content(self):
        return xml_to_dict(
            ET.fromstring(self.response.text)
        )




