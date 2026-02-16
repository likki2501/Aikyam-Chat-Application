package com.aikyam.app.entities;

import java.util.ArrayList;
import java.util.List;

import com.aikyam.app.enums.UserStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AppUser extends BaseEntity {
	@Id
	@GeneratedValue(strategy =GenerationType.IDENTITY)
	@Column(name = "user_id")
	@EqualsAndHashCode.Include
	private Long id;
	@Column(nullable = false,unique = true)
	private String email;
	@Column(name = "password_hash",nullable = false)
	private String passwordHash;
	
	private String name;
	@Enumerated(EnumType.STRING)
	private UserStatus status = UserStatus.ACTIVE;
	@OneToOne(mappedBy = "user",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	private MatrixAccount matrixAccount;
	@OneToMany(mappedBy = "user",fetch = FetchType.LAZY)
	private List<ChatMessage> sentMessages = new ArrayList<>();
	
	@Override
	public String toString() {
	    return "AppUser{id=" + id + ", email='" + email + "'}";
	}

}
