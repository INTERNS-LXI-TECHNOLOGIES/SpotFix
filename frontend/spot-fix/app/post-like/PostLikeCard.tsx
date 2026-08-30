"use client";

import { TicketVoteResourceApi ,TicketResourceApi} from "@/src/app/shared/api/apis";
import { TicketVoteDTO } from "@/src/app/shared/api/docs";
import { useState, useEffect } from "react";
import { FiHeart } from "react-icons/fi";

const voteApi = new TicketVoteResourceApi();
const ticketApi = new TicketResourceApi();
const MOCK_CURRENT_USER_ID = 1;

interface PostLikeProps {
  myTicket: number;
}

export default function PostLike({ myTicket }: PostLikeProps) {
  const [result, setResult] = useState<TicketVoteDTO | null>(null);
  const [voteCount, setVoteCount] = useState<number | null>(null);

const [buttonIsActive,setButtonIsActive] = useState<boolean>(true);
const [isLiked,setIsLiked] = useState<boolean>(false);



  useEffect(() => {

    async function fetchInitialCount(){

      try {

        const count = await voteApi.countTicketVotes({
          ticketIdEquals: myTicket,
        });
        setVoteCount(count);

      } catch (error) {
        console.error("Error fetching vote count:", error);
      }
    }

    if (myTicket) {
      fetchInitialCount();
    }
  }, [myTicket]);


  const likeEvent = async (myTicket: number) => {
    console.log("Like clicked!");
    console.log("Ticket ID:", myTicket);

    try {

      const vote: TicketVoteDTO = {
        voteType: "UPVOTE",
        createdDate: new Date(),
        ticket: { id: myTicket, createdDate: new Date() },
        user: { id: MOCK_CURRENT_USER_ID },
      };

     const checkTicket = await ticketApi.getTicket({id:myTicket});
     const user = checkTicket.reportedBy;

     const votes = await voteApi.getAllTicketVotes({ticketIdEquals: myTicket,});

const allReadyLiked = votes.some((vote) =>

vote.user?.id === MOCK_CURRENT_USER_ID && vote.voteType === "UPVOTE"

    );


if(allReadyLiked){
   setIsLiked(true);
    setButtonIsActive(false);

    }else{

console.log("Status " ,allReadyLiked);

      const response = await voteApi.createTicketVote({ ticketVoteDTO: vote });
      setResult(response);
        }



      const count = await voteApi.countTicketVotes({
        ticketIdEquals: myTicket,
      });

      setVoteCount(count);
      console.log("My Vote Count : ", count);

    } catch (error) {
      console.error("Error creating vote:", error);
    }
  };

  return (

    <div className="flex items-center gap-2">
      <button

      disabled={!buttonIsActive}

      onClick={() => likeEvent(myTicket)} className="p-1 hover:text-red-500">

        <FiHeart  />


      </button>


      <span>{voteCount === null ? "..." : voteCount}</span>
    </div>
  );
}






