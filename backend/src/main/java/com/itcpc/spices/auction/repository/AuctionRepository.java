
package com.itcpc.spices.auction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.itcpc.spices.auction.entity.Auction;

@Repository
public interface AuctionRepository extends JpaRepository<Auction, Long> {

}
