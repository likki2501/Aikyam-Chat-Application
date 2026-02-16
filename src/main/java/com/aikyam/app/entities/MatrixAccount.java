package com.aikyam.app.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "matrix_account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MatrixAccount extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@EqualsAndHashCode.Include
	private Long id;
	
	@Column(name = "matrix_user_id",nullable = false,unique = true)
	private String matrixUserId;	//@user:server
	@Column(name = "matrix_access_token",nullable = false)
	private String accessToken;
	@OneToOne
	@JoinColumn(name = "app_user_id",nullable = false)
	private AppUser user;
	
	@Override
	public String toString() {
	    return "MatrixAccount{id=" + id + ", matrixUserId='" + matrixUserId + "'}";
	}

}
