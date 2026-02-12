package com.aikyam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aikyam.app.entities.MatrixAccount;

@Repository
public interface MatrixAccountRepository extends JpaRepository<MatrixAccount,Long> {

	MatrixAccount findByAccessToken(String token);

	MatrixAccount findByMatrixUserId(String matrixUserId);

}
