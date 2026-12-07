import random
import uuid
from typing import List, Optional

from pydantic import BaseModel, ConfigDict, Field


def random_id():
    return random.randint(10**8, 10**9)


def random_name(prefix):
    return f"{prefix}_{uuid.uuid4().hex[:8]}"


class Model(BaseModel):
    model_config = ConfigDict(populate_by_name=True)

    def payload(self):
        return self.model_dump(by_alias=True, exclude_none=True)


class Category(Model):
    id: int = 1
    name: str = "Dogs"


class Tag(Model):
    id: int = 1
    name: str = "friendly"


class Pet(Model):
    id: int = Field(default_factory=random_id)
    category: Category = Field(default_factory=Category)
    name: str = Field(default_factory=lambda: random_name("pet"))
    photo_urls: List[str] = Field(alias="photoUrls",
                                  default_factory=lambda: ["https://example.com/pet.jpg"])
    tags: List[Tag] = Field(default_factory=lambda: [Tag()])
    status: str = "available"


class Order(Model):
    id: int = Field(default_factory=random_id)
    pet_id: int = Field(alias="petId", default_factory=random_id)
    quantity: int = 2
    ship_date: Optional[str] = Field(alias="shipDate", default=None)
    status: str = "placed"
    complete: bool = False


class User(Model):
    id: int = Field(default_factory=random_id)
    username: str = Field(default_factory=lambda: random_name("user"))
    first_name: str = Field(alias="firstName", default="Ivan")
    last_name: str = Field(alias="lastName", default="Testov")
    email: str = "test@example.com"
    password: str = Field(default_factory=lambda: random_name("pwd"))
    phone: str = "+70000000000"
    user_status: int = Field(alias="userStatus", default=1)


class ApiResponse(Model):
    code: int
    type: str
    message: str
