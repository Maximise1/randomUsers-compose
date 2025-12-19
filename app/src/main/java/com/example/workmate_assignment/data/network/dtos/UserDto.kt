package com.example.workmate_assignment.data.network.dtos

import com.example.workmate_assignment.domain.model.UserDetails
import databases.User

data class RandomUserResponseDto(
    val results: List<UserDto>
)

data class UserDto(
    val gender: String,
    val name: NameDto,
    val location: LocationDto,
    val email: String,
    val login: LoginDto,
    val dob: DobDto,
    val registered: RegisteredDto,
    val phone: String,
    val cell: String,
    val id: IdDto,
    val picture: PictureDto,
    val nat: String
)

data class NameDto(
    val title: String,
    val first: String,
    val last: String
)

data class LocationDto(
    val street: StreetDto,
    val city: String,
    val state: String,
    val country: String,
    val postcode: String,
    val coordinates: CoordinatesDto,
    val timezone: TimezoneDto
)

data class StreetDto(
    val number: Int,
    val name: String
)

data class CoordinatesDto(
    val latitude: String,
    val longitude: String
)

data class TimezoneDto(
    val offset: String,
    val description: String
)

data class LoginDto(
    val uuid: String,
    val username: String,
    val password: String,
    val salt: String,
    val md5: String,
    val sha1: String,
    val sha256: String
)

data class DobDto(
    val date: String,
    val age: Int
)

data class RegisteredDto(
    val date: String,
    val age: Int
)

data class IdDto(
    val name: String?,
    val value: String?
)

data class PictureDto(
    val large: String,
    val medium: String,
    val thumbnail: String
)

private fun Any.postcodeToString(): String = when (this) {
    is String -> this
    is Double -> this.toLong().toString()
    is Int -> this.toString()
    else -> this.toString()
}

fun UserDto.toEntity(
    largePath: String,
    mediumPath: String,
    thumbPath: String
): User {
    return User(
        uuid = login.uuid,
        gender = gender,
        title = name.title,
        firstName = name.first,
        lastName = name.last,
        streetNumber = location.street.number.toLong(),
        streetName = location.street.name,
        city = location.city,
        state = location.state,
        country = location.country,
        postcode = location.postcode.postcodeToString(),
        latitude = location.coordinates.latitude,
        longitude = location.coordinates.longitude,
        timezoneOffset = location.timezone.offset,
        timezoneDescription = location.timezone.description,
        email = email,
        phone = phone,
        cell = cell,
        username = login.username,
        password = login.password,
        salt = login.salt,
        md5 = login.md5,
        sha1 = login.sha1,
        sha256 = login.sha256,
        dobDate = dob.date,
        dobAge = dob.age.toLong(),
        registeredDate = registered.date,
        registeredAge = registered.age.toLong(),
        idName = id.name,
        idValue = id.value,
        pictureLarge = largePath,
        pictureMedium = mediumPath,
        pictureThumbnail = thumbPath,
        nat = nat
    )
}

fun UserDto.toDomainDetails(
    largePath: String,
    mediumPath: String,
    thumbPath: String
): UserDetails {
    return UserDetails(
        uuid = login.uuid,
        gender = gender,
        title = name.title,
        firstName = name.first,
        lastName = name.last,
        streetNumber = location.street.number.toLong(),
        streetName = location.street.name,
        city = location.city,
        state = location.state,
        country = location.country,
        postcode = location.postcode,
        latitude = location.coordinates.latitude,
        longitude = location.coordinates.longitude,
        timezoneOffset = location.timezone.offset,
        timezoneDescription = location.timezone.description,
        email = email,
        phone = phone,
        cell = cell,
        username = login.username,
        password = login.password,
        salt = login.salt,
        md5 = login.md5,
        sha1 = login.sha1,
        sha256 = login.sha256,
        dobDate = dob.date,
        dobAge = dob.age.toLong(),
        registeredDate = registered.date,
        registeredAge = registered.age.toLong(),
        idName = id.name,
        idValue = id.value,
        pictureLarge = largePath,
        pictureMedium = mediumPath,
        pictureThumbnail = thumbPath,
        nat = nat
    )
}

/* fun UserDto.toDomain(): com.example.workmate_assignment.domain.model.User {
    return com.example.workmate_assignment.domain.model.User(
        id = login.uuid,
        fullName = "${name.first} ${name.last}",
        thumbnailUri = picture.thumbnail,
        largeUri = picture.large,
        phone = phone,
        dobAge = dob.age.toLong(),
        dobDate = dob.date,
        nat = nat,
        gender = gender,
        title = name.title
    )
}*/