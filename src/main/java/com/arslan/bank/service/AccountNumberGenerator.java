package com.arslan.bank.service;

/**
 * Yeni hesap numaralarını üretir. Arayüz olarak ayrılması sayesinde testlerde
 * numaralar önceden bilinir; rastgele ya da saate bağlı bir üretici gerekmez.
 */
public interface AccountNumberGenerator {

    String next();
}
