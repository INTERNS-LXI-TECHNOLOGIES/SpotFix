"use client"

import {useState} from "react";

import { FiHeart } from "react-icons/fi";
import {CommentsResourceApi} from "@/src/app/shared/api/apis";
import {CommentDTO}  from "@/src/app/shared/docs";
import {FiMessageSquare} from "react-icons/fi";

interface PostCommentsCardProps { myTicket: number; }

export default function PostCommentsCard(myTicket:id){
const [isActive,setIsActive] = useState(false);

const [comments ,setMyComments] = useState("");




return(

<div>

<button onClick ={() => setIsActive(!isActive)}>
<FiMessageSquare>

</button>

</div>

 );


    }