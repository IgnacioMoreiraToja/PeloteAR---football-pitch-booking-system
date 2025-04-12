package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.repositories.UserRepository
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

typealias ApplicationUser = ar.edu.unq.pelotear.model.User

@Service
class CustomerUserDetailsServiceImpl(
    private val userRepository: UserRepository
): UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        return userRepository.findByNickname(username)
            ?.mapToUserDetails()
            ?: throw UsernameNotFoundException(username)
    }

    private fun ApplicationUser.mapToUserDetails(): UserDetails {
        return User.builder()
            .username(this.nickname)
            .password(this.password)
            .build()
    }
}